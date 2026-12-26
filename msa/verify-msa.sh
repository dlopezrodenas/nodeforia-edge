#!/usr/bin/env bash
#
# SPDX-FileCopyrightText: Copyright The Thingsboard Authors
# SPDX-FileCopyrightText: Copyright The NodeForIA Authors
# SPDX-License-Identifier: Apache-2.0
#

# CI entry point, run in a disposable checkout with a local Server image.
set -euo pipefail
cd "$(dirname "$0")/.."
export SERVER_IMAGE=${SERVER_IMAGE:?Set SERVER_IMAGE to the local NodeForIA Server image}
SERVER_IMAGE=$(docker image inspect --format '{{.Id}}' "$SERVER_IMAGE")
repo="nf003-$(cat /proc/sys/kernel/random/uuid)"
echo "Image namespace: $repo; Server: $SERVER_IMAGE"
docker compose version
bash msa/test-compose.sh
mvn -B -ntp clean install -DskipTests -Ddockerfile.skip=false -Ddocker.repo="$repo"
version=$(mvn -q -DforceStdout help:evaluate -Dexpression=project.version)
sha256sum application/target/tb-edge.deb
bash msa/test-images.sh "$repo" "$version"
bash msa/test-install-failure.sh
bash msa/test-packaging.sh "$repo" "$version"
python3 -B msa/edge-black-box-tests/smoke.py
for profile in postgres hybrid; do
  mvn -B -ntp -pl msa/edge-black-box-tests -am clean install \
    -DblackBoxTests.skip=false -Ddatabase="$profile"
  reports=msa/edge-black-box-tests/target/surefire-reports
  for suite in EdgeStackTest EdgeBlackBoxTest; do
    grep -q 'Tests run: 1, Failures: 0, Errors: 0, Skipped: 0' \
      "$reports/tech.nodeforia.server.msa.$suite.txt"
  done
  mkdir -p "target/$repo"
  cp -r "$reports" "target/$repo/$profile"
done
