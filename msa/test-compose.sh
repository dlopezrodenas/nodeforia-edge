#!/usr/bin/env bash
#
# SPDX-FileCopyrightText: Copyright The Thingsboard Authors
# SPDX-FileCopyrightText: Copyright The NodeForIA Authors
# SPDX-License-Identifier: Apache-2.0
#

set -euo pipefail
root=$(cd "$(dirname "$0")/.." && pwd)
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
dir="$tmp/edge with spaces"
mkdir "$dir"
cp "$root/docker-edge/"{.env,*.sh,*.yml,*.env} "$dir/"
cd "$tmp"
for script in "$dir"/*.sh "$root"/msa/*/docker/*.sh; do
  bash -n "$script"
done
for profile in postgres hybrid; do
  sed -i "s/^DATABASE=.*/DATABASE=$profile/" "$dir/.env"
  for action in install-tb start-services stop-services; do
    bash "$dir/docker-$action.sh" --config-only
  done
done
sed -i 's/^DATABASE=.*/DATABASE=invalid/' "$dir/.env"
if bash "$dir/docker-start-services.sh" --config-only 2>"$tmp/error"; then exit 1; fi
grep -q 'Unknown DATABASE' "$tmp/error"
echo COMPOSE_OK
