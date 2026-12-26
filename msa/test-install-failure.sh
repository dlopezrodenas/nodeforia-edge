#!/usr/bin/env bash
#
# SPDX-FileCopyrightText: Copyright The Thingsboard Authors
# SPDX-FileCopyrightText: Copyright The NodeForIA Authors
# SPDX-License-Identifier: Apache-2.0
#

set -euo pipefail
cd "$(dirname "$0")"
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
chmod 755 "$tmp"
printf '#!/bin/sh\nexit 42\n' > "$tmp/install-tb-edge.sh"
chmod 755 "$tmp/install-tb-edge.sh"
status=0
docker run --rm -e INSTALL_TB_EDGE=true \
  -v "$tmp/install-tb-edge.sh:/usr/bin/install-tb-edge.sh:ro" \
  "$(cat tb-edge/target/image.id)" || status=$?
if [[ $status != 42 ]]; then
  echo "Installer exit code was lost: expected 42, got $status" >&2
  exit 1
fi
