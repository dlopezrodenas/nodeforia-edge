#!/usr/bin/env bash
#
# SPDX-FileCopyrightText: Copyright The Thingsboard Authors
# SPDX-FileCopyrightText: Copyright The NodeForIA Authors
# SPDX-License-Identifier: Apache-2.0
#

set -euo pipefail
cd "$(dirname "$0")"
for name in tb-edge tb-edge-node; do
  image="${1:?isolated repository required}/$name:${2:?version required}"
  expected=$(cat "$name/target/image.id")
  actual=$(docker image inspect --format '{{.Id}}' "$image")
  if [[ -z "$expected" || "$actual" != "$expected" ]]; then
    echo "Unexpected image ID for $image: $actual (built $expected)" >&2
    exit 1
  fi
  docker run --rm "$expected" java -version
  echo "$name $actual"
done
