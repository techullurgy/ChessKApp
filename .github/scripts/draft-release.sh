#!/usr/bin/env bash
# Helpers for the per-branch draft release "Previews-<branch>".
#   draft-release.sh ensure                 -> prints the release id (creates the draft if needed)
#   draft-release.sh upload <id> <file> [name]  -> replaces/uploads one asset
#   draft-release.sh describe <id>          -> rewrites the description from the current assets
set -euo pipefail
: "${GH_TOKEN:?}" "${GITHUB_REPOSITORY:?}" "${BRANCH:?}"
SAFE_BRANCH="${BRANCH//\//-}"
TITLE="Previews-${BRANCH}"
API="repos/$GITHUB_REPOSITORY"

case "${1:-}" in
  ensure)
    rid="$(gh api --paginate "$API/releases?per_page=100" --jq ".[] | select(.draft and .name == \"$TITLE\") | .id" | head -n1)"
    if [ -z "$rid" ]; then
      rid="$(gh api -X POST "$API/releases" -f tag_name="previews-${SAFE_BRANCH}" -f name="$TITLE" \
              -f target_commitish="$GITHUB_SHA" -F draft=true -f body="Building..." --jq .id)"
    fi
    echo "$rid"
    ;;
  upload)
    rid="$2"; file="$3"; name="${4:-$(basename "$file")}"
    for id in $(gh api "$API/releases/$rid" --jq ".assets[] | select(.name == \"$name\") | .id"); do
      gh api -X DELETE "$API/releases/assets/$id"
    done
    gh api -X POST "https://uploads.github.com/$API/releases/$rid/assets?name=$name" \
      -H "Content-Type: application/octet-stream" --input "$file" > /dev/null
    echo "Uploaded $name"
    ;;
  describe)
    rid="$2"
    {
      echo "Builds for branch \`$BRANCH\`, produced by one CI workflow."
      echo
      echo "- Commit: [\`${GITHUB_SHA:0:7}\`]($GITHUB_SERVER_URL/$GITHUB_REPOSITORY/commit/$GITHUB_SHA)"
      echo "- Workflow run: [#$GITHUB_RUN_NUMBER]($GITHUB_SERVER_URL/$GITHUB_REPOSITORY/actions/runs/$GITHUB_RUN_ID)"
      echo "- Updated: $(date -u '+%Y-%m-%d %H:%M UTC')"
      echo
      echo "| Asset | What it is |"
      echo "|---|---|"
      gh api "$API/releases/$rid" --jq '.assets[].name' | sort | while read -r n; do
        case "$n" in
          Previews-*.zip) d="Android Compose @Preview screenshots (Android CLI)";;
          *-android-*.apk) d="Android debug APK";;
          *-backend-*.jar) d="Backend (Spring Boot executable jar; Java 25)";;
          *.deb) d="Desktop app, Linux";;
          *.msi) d="Desktop app, Windows";;
          *.dmg) d="Desktop app, macOS";;
          *-ios-simulator*.zip) d="iOS simulator debug app (.app, zipped)";;
          *) d="";;
        esac
        echo "| \`$n\` | $d |"
      done
    } > "${RUNNER_TEMP:-/tmp}/body.md"
    gh api -X PATCH "$API/releases/$rid" -f name="$TITLE" -F draft=true -F body=@"${RUNNER_TEMP:-/tmp}/body.md" > /dev/null
    ;;
  *) echo "usage: $0 ensure|upload|describe" >&2; exit 2;;
esac
