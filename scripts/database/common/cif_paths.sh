#!/usr/bin/env bash

: "${DT_CIF_ROOT:?DT_CIF_ROOT is not set}"
: "${DT_CIF_PROPERTIES:?DT_CIF_PROPERTIES is not set}"

INPUT_FOLDER="$(get_property dt.cifreader.ciffile.input.path)"
OUTPUT_FOLDER="$(get_property dt.cifreader.ciffile.output.path)"
FULL_FOLDER="$(get_property dt.cifreader.ciffile.full.path)"
UPDATE_FOLDER="$(get_property dt.cifreader.ciffile.update.path)"

CIF_FULL_INPUT="${DT_CIF_ROOT%/}/${INPUT_FOLDER%/}/${FULL_FOLDER%/}"
CIF_FULL_OUTPUT="${DT_CIF_ROOT%/}/${OUTPUT_FOLDER%/}/${FULL_FOLDER%/}"

CIF_UPDATE_INPUT="${DT_CIF_ROOT%/}/${INPUT_FOLDER%/}/${UPDATE_FOLDER%/}"
CIF_UPDATE_OUTPUT="${DT_CIF_ROOT%/}/${OUTPUT_FOLDER%/}/${UPDATE_FOLDER%/}"

# Where finished folders go once the apply step has dealt with them.
# Override with these properties if the folder names change.
APPLIED_FOLDER="$(get_property dt.cifreader.ciffile.applied.path || echo 04-Fully_Applied_Downloads)"
FAILED_FOLDER="$(get_property dt.cifreader.ciffile.failed.path || echo 05-Failed_Downloads)"

CIF_FULL_APPLIED="${DT_CIF_ROOT%/}/${APPLIED_FOLDER%/}/${FULL_FOLDER%/}"
CIF_FULL_FAILED="${DT_CIF_ROOT%/}/${FAILED_FOLDER%/}/${FULL_FOLDER%/}"
CIF_UPDATE_APPLIED="${DT_CIF_ROOT%/}/${APPLIED_FOLDER%/}/${UPDATE_FOLDER%/}"
CIF_UPDATE_FAILED="${DT_CIF_ROOT%/}/${FAILED_FOLDER%/}/${UPDATE_FOLDER%/}"
