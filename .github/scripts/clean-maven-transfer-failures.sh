#!/usr/bin/env bash
#
# Removes failed Maven transfer markers from the local repository cache.
#
# Artifact touch files only remain for failed or absent artifacts. Metadata
# status files also contain successful update timestamps, so those are removed
# only when they contain a transfer error.

set -euo pipefail

repository="${1:-$HOME/.m2/repository}"

if [[ ! -d "$repository" ]]; then
  exit 0
fi

find "$repository" -name '*.lastUpdated' -delete

while IFS= read -r -d '' file; do
  if grep -q '\.error=' "$file"; then
    rm -f "$file"
  fi
done < <(find "$repository" -name 'resolver-status.properties' -print0)
