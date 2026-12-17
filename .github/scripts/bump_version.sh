#!/usr/bin/env bash
set -euo pipefail

VERSION_FILE="app_version_code.gradle.kts"
DATE_OVERRIDE=""
DRY_RUN=false

while [[ $# -gt 0 ]]; do
  case "$1" in
    --file)
      VERSION_FILE="$2"
      shift 2
      ;;
    --date)
      DATE_OVERRIDE="$2"
      shift 2
      ;;
    --dry-run)
      DRY_RUN=true
      shift
      ;;
    *)
      echo "Unknown option: $1" >&2
      exit 1
      ;;
  esac
done

if [[ ! -f "$VERSION_FILE" ]]; then
  echo "Version file not found: $VERSION_FILE" >&2
  exit 1
fi

if [[ -n "$DATE_OVERRIDE" ]]; then
  if [[ ! "$DATE_OVERRIDE" =~ ^([0-9]{4})-([0-9]{2})-([0-9]{2})$ ]]; then
    echo "Invalid --date format (expected YYYY-MM-DD): $DATE_OVERRIDE" >&2
    exit 1
  fi
  FULL_YEAR="${BASH_REMATCH[1]}"
  YY="${FULL_YEAR:2:2}"
  MM="${BASH_REMATCH[2]}"
  DD="${BASH_REMATCH[3]}"
else
  YY="$(date -u +%y)"
  MM="$(date -u +%m)"
  DD="$(date -u +%d)"
fi

CURRENT_CODE="$(sed -n 's/^val appVersionCode by extra { \([0-9][0-9]*\) }$/\1/p' "$VERSION_FILE")"
if [[ -z "$CURRENT_CODE" ]]; then
  echo "Could not parse appVersionCode from $VERSION_FILE" >&2
  exit 1
fi

CURRENT_NAME="$(sed -n 's/^val appVersionName by extra { "\([^"]*\)" }$/\1/p' "$VERSION_FILE")"

# Always increment versionCode by +1
NEW_CODE=$((10#${CURRENT_CODE} + 1))

# Version name follows YY.MM.DD (with .1, .2, ... for multiple releases on the same UTC date)
TODAY_NAME="${YY}.${MM}.${DD}"
SAME_DAY_REGEX="^${YY}\.${MM}\.${DD}\.([0-9]+)$"

if [[ "$CURRENT_NAME" == "$TODAY_NAME" ]]; then
  NEW_NAME="${TODAY_NAME}.1"
elif [[ "$CURRENT_NAME" =~ $SAME_DAY_REGEX ]]; then
  NEXT_REVISION=$((10#${BASH_REMATCH[1]} + 1))
  NEW_NAME="${TODAY_NAME}.${NEXT_REVISION}"
else
  NEW_NAME="$TODAY_NAME"
fi

TAG_NAME="v${NEW_NAME}"

if [[ "$DRY_RUN" == "false" ]]; then
  cat > "$VERSION_FILE" <<EOF
val appVersionCode by extra { ${NEW_CODE} }
val appVersionName by extra { "${NEW_NAME}" }
EOF
fi

echo "Bumped version: ${NEW_NAME} (versionCode=${NEW_CODE}, tag=${TAG_NAME})"

if [[ -n "${GITHUB_OUTPUT:-}" ]]; then
  {
    echo "version_code=${NEW_CODE}"
    echo "version_name=${NEW_NAME}"
    echo "tag_name=${TAG_NAME}"
  } >> "$GITHUB_OUTPUT"
fi
