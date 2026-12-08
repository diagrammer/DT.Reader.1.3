#!/usr/bin/env bash
set -euo pipefail
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
source "$SCRIPT_DIR/common/cif_import_common.sh"
source "$SCRIPT_DIR/common/cif_paths.sh"
ROOT="$CIF_FULL_OUTPUT"
DB="${DT_DB_NAME:?DT_DB_NAME is not set}"

init_import

ROOT="$(realpath -e -- "$ROOT")"

# Discover parsed FULL extract folders
find "$ROOT" -mindepth 1 -maxdepth 1 -type d -print0 \
    > "$WORK/folders"

mapfile -d '' -t folders < "$WORK/folders"

# Expect exactly one FULL extract
[[ "${#folders[@]}" -eq 1 ]] || \
    die "Expected one FULL extract folder, found ${#folders[@]}"

DATA_DIR="${folders[0]}"

validate_path "$DATA_DIR"

[[ -f "$DATA_DIR/hd.csv" && -f "$DATA_DIR/import_report.json" ]] || \
    die "Incomplete parsed folder: $DATA_DIR"

echo "Selected FULL extract: $DATA_DIR"

# Lookup the files
LOC="$DATA_DIR/loc.csv"
SCHED="$DATA_DIR/schedule.csv"
EVENTS="$DATA_DIR/events.csv"
HD="$DATA_DIR/hd.csv"
for f in "$LOC" "$SCHED" "$EVENTS" "$HD"; do
    [[ -f "$f" ]] || die "Missing file: $f"
done
EXTRACT_DATE="$(extract_date "$DATA_DIR")"
FILE_HASH="$(read_hash "$DATA_DIR")"
TMP_SQL="$WORK/full.sql"

# Create the SQL directly here
cat > "$TMP_SQL" <<SQL
\\set ON_ERROR_STOP on

\\echo '🔹 Loading full extract'

\\echo '🔹 Loading locations from ${LOC} into locations.locations'
\\copy locations.locations(record_id,tiploc,caps_id,nalco,nlc_check,tps_desc,stanox,pompcp,crs,capri_desc, new_tiploc) FROM '${LOC}' WITH (FORMAT csv, HEADER false)

\\echo '🔹 Populating locations.tiplocs_master from locations.locations'
INSERT INTO locations.tiplocs_master (tiploc)
SELECT DISTINCT l.tiploc
FROM locations.locations l;

\\echo '🔹 Populating locations.tiplocs_versions from locations.locations'
INSERT INTO locations.tiplocs_versions (
    tiploc,
    caps_id,
    nalco,
    nlc_check,
    tps_desc,
    stanox,
    pompcp,
    crs,
    capri_desc,
    new_tiploc,
    valid_from,
    valid_to
)
SELECT
    l.tiploc,
    l.caps_id,
    l.nalco,
    l.nlc_check,
    l.tps_desc,
    l.stanox,
    l.pompcp,
    l.crs,
    l.capri_desc,
    l.new_tiploc,
    DATE '${EXTRACT_DATE}',
    NULL
FROM locations.locations l;

\\echo '🔹 Loading schedules from ${SCHED}'
\\copy schedules.schedules(action,uid,wttid,stp_ind,start_date,end_date,days_run,toc,origin,destination,start_time,end_time,schedule_json) FROM '${SCHED}' WITH (FORMAT csv, HEADER false)

\\echo '🔹 Loading station events into staging table from ${EVENTS}'
\\copy cif_import.station_events_tmp(uid,stp_ind,start_date,leg_no,day_offset,location,wtt_event,pub_event,platform,event_type,pathing,engineering,srt_adjustment,performance) FROM '${EVENTS}' WITH (FORMAT csv, HEADER false)

-- -------------------------------
-- Populate production events
-- -------------------------------
\echo '🔹 Linking station events to schedules'

INSERT INTO schedules.station_events (
    schedule_id,
    leg_no,
    day_offset,
    location,
    wtt_event,
    pub_event,
    platform,
    event_type,
    pathing,
    engineering,
    srt_adjustment,
    performance
)
SELECT
    s.schedule_id,
    e.leg_no,
    e.day_offset,
    e.location,
    e.wtt_event,
    e.pub_event,
    e.platform,
    e.event_type,
    e.pathing,
    e.engineering,
    e.srt_adjustment,
    e.performance
FROM cif_import.station_events_tmp e
JOIN schedules.schedules s
  ON s.uid       = e.uid
 AND s.stp_ind    = e.stp_ind
 AND s.start_date = e.start_date;

\echo '=============================='
\echo '🎉 FULL SQL stage complete'
\echo '=============================='


SQL

# Make sure we have a clean database
cat > "$WORK/empty.sql" <<'SQL'
LOCK TABLE locations.locations, locations.tiplocs_master, locations.tiplocs_versions,
 schedules.schedules, schedules.station_events, cif_import.station_events_tmp,
 cif_import.stage_schedules_update, cif_import.stage_station_events_update,
 cif_import.stage_schedules_delete, cif_import.stage_locations_update IN ACCESS EXCLUSIVE MODE;
DO $$
DECLARE t regclass; occupied boolean;
BEGIN
 FOREACH t IN ARRAY ARRAY['locations.locations','locations.tiplocs_master','locations.tiplocs_versions',
 'schedules.schedules','schedules.station_events','cif_import.station_events_tmp',
 'cif_import.stage_schedules_update','cif_import.stage_station_events_update',
 'cif_import.stage_schedules_delete','cif_import.stage_locations_update']::regclass[] LOOP
   EXECUTE format('SELECT EXISTS (SELECT 1 FROM %s)', t) INTO occupied;
   IF occupied THEN RAISE EXCEPTION 'Table % is not empty', t; END IF;
 END LOOP;
END $$;
SQL

# Create the audit record
"$SCRIPT_DIR/common/Mark_Import_Applied.sh" "$FILE_HASH" > "$WORK/audit.sql"

# Run as one giant transaction
prepare_audit "$FILE_HASH" "$EXTRACT_DATE" F

if ( apply_transaction "$FILE_HASH" "$WORK/empty.sql" "$TMP_SQL" ); then
        move_parsed "$DATA_DIR" "$CIF_FULL_APPLIED"
    else
        move_parsed "$DATA_DIR" "$CIF_FULL_FAILED"
        die "Full import $extract failed and was moved to $CIF_FULL_FAILED"
fi


