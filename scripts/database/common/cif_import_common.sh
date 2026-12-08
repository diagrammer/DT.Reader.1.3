#!/usr/bin/env bash
# Shared helpers; source from an orchestration script.
die() { echo "$*" >&2; exit 1; }
init_import() {
    local cmd
    for cmd in psql jq flock date realpath; do command -v "$cmd" >/dev/null || die "Missing command: $cmd"; done
    # Both orchestrators must use the same lock path (including across environments).
    LOCK_FILE="${CIF_LOCK_FILE:-/var/lock/cif-update.lock}"
    exec 9>>"$LOCK_FILE"
    flock -n 9 || die 'Another CIF application is running.'
    WORK="$(mktemp -d)"
    trap 'rm -rf -- "$WORK"' EXIT
    trap 'exit 130' INT
    trap 'exit 143' TERM
}

query() {
    psql -X -w -d "$DB" -v ON_ERROR_STOP=1 -At -c "$1"
}

validate_path() {
    # Paths are embedded in psql copy commands by the original SQL generators.
    [[ "$1" != *"'"* && "$1" != *\\* && "$1" != *$'\n'* && "$1" != *$'\r'* ]] || die "Unsupported path: $1"
}

extract_date() {
    local raw iso
    raw="$(sed -n '2p' "$1/hd.csv" | cut -d',' -f3)" || return 1
    [[ "$raw" =~ ^[0-9]{6}$ ]] || die "Invalid HD date in $1"
    iso="20${raw:4:2}-${raw:2:2}-${raw:0:2}"
    [[ "$(date -d "$iso" +%F)" == "$iso" ]] || die "Invalid HD date: $iso"
    printf '%s\n' "$iso"
}

read_hash() {
    local hash
    hash="$(jq -er '.hash' "$1/import_report.json")" || return 1
    [[ "$hash" =~ ^[a-fA-F0-9]{64}$ ]] || die "Invalid hash in $1"
    printf '%s\n' "$hash"
}

audit_status() {
    query "SELECT status FROM cif_import.import_audit WHERE file_hash = '$1' AND extract_date = '$2' AND update_ind = '$3';"
}

prepare_audit() {
    local hash="$1" extract="$2" kind="$3" result
    # Only successfully parsed files can enter the application phase.
    result="$(query "WITH changed AS (UPDATE cif_import.import_audit SET status = 'APPLYING' WHERE file_hash = '$hash' AND extract_date = '$extract' AND update_ind = '$kind' AND status = 'PARSED' RETURNING 1) SELECT count(*) FROM changed;")"
    [[ "$result" == 1 ]] || die "Expected one PARSED audit row for $hash; got $result"
}

apply_transaction() {
    local hash="$1"; shift
    local args=() f status
    for f in "$@"; do args+=(-f "$f"); done
    if psql -X -w -d "$DB" -v ON_ERROR_STOP=1 --single-transaction "${args[@]}" -f "$WORK/audit.sql"; then
        echo "Committed CIF import: $hash"
    else
        # A lost connection at COMMIT can make the outcome ambiguous. Never overwrite APPLIED.
        status="$(query "SELECT status FROM cif_import.import_audit WHERE file_hash = '$hash';")" || die 'Cannot establish transaction outcome; inspect audit before retry.'
        if [[ "$status" == APPLIED ]]; then
            echo 'Audit confirms commit despite psql failure.' >&2
        elif [[ "$status" == APPLYING ]]; then
            query "UPDATE cif_import.import_audit SET status = 'FAILED' WHERE file_hash = '$hash' AND status = 'APPLYING';" >/dev/null
            die 'Application failed; inspect logs before resetting audit to PARSED.'
        else
            die "Unexpected audit status after failure: $status"
        fi
    fi
}

# move_parsed <folder> <destination-root>
# Moves a parsed folder out of the parsed area (03) into the applied (04) or
# failed (05) area. If a folder of the same name is already there, the moved one
# gets a timestamp suffix rather than overwriting or halting the run.
move_parsed() {
    local dir="$1" dest="$2" target
    mkdir -p -- "$dest"
    target="$dest/$(basename -- "$dir")"
    [[ ! -e "$target" ]] || target="$target.$(date +%Y%m%d%H%M%S)"
    mv -- "$dir" "$target"
    echo "Moved $(basename -- "$dir") -> $target"
}

# hd_line <file>: first line (the HD record) of a CIF file, plain or .gz, CR removed.
hd_line() {
    local f="$1" line=""
    if [[ "$f" == *.gz ]]; then
        IFS= read -r line < <(gzip -dc -- "$f" 2>/dev/null) || true
    else
        IFS= read -r line < "$f" || true
    fi
    printf '%s\n' "${line%$'\r'}"
}

# hd_file_date <file>: HD extract date as YYYY-MM-DD; fails if line 1 is not a valid HD record.
# HD layout: chars 1-2 "HD", 3-22 mainframe id, 23-28 extract date DDMMYY, 29-32 time,
#            33-39 current file ref, 40-46 last file ref, 47 update indicator (U/F).
hd_file_date() {
    local line raw iso
    line="$(hd_line "$1")"
    [[ "${line:0:2}" == "HD" ]] || return 1
    raw="${line:22:6}"
    [[ "$raw" =~ ^[0-9]{6}$ ]] || return 1
    iso="20${raw:4:2}-${raw:2:2}-${raw:0:2}"
    [[ "$(date -d "$iso" +%F 2>/dev/null)" == "$iso" ]] || return 1
    printf '%s\n' "$iso"
}

# attach_sources <input-dir> <parsed-dir>
# Java leaves each unzipped source file in the input area. Move every source file
# into the parsed folder with the same extract date, so file and result travel
# together to 04 or 05. A file with no matching parsed folder is left in place.
attach_sources() {
    local in="$1" parsed="$2" map="" dir f d base
    [[ -d "$in" && -d "$parsed" ]] || return 0
    for dir in "$parsed"/*/; do
        [[ -f "${dir}hd.csv" ]] || continue
        map+="$(extract_date "${dir%/}")|${dir%/}"$'\n'
    done
    for f in "$in"/*; do
        [[ -f "$f" ]] || continue
        base="$(basename -- "$f")"
        d="$(hd_file_date "$f")" || { echo "Skipping $base: no valid HD record" >&2; continue; }
        dir="$(awk -F'|' -v d="$d" '$1==d { sub(/^[^|]*\|/, ""); print; exit }' <<<"$map")"
        if [[ -z "$dir" ]]; then
            echo "No parsed folder for extract $d; leaving $base in place" >&2
            continue
        fi
        if [[ -e "$dir/$base" ]]; then
            echo "Already inside $dir: $base; leaving the input copy in place" >&2
            continue
        fi
        mv -- "$f" "$dir/"
        echo "Filed source $base -> $dir"
    done
}

get_property() {
    local key="$1"

    awk -F= -v key="$key" '
        $1 == key {
            sub(/^[^=]*=/, "")
            sub(/\r$/, "")
            print
            found = 1
            exit
        }
        END {
            if (!found) exit 1
        }
    ' "$DT_CIF_PROPERTIES"
}
