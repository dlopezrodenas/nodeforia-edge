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
for name in tb-edge tb-edge-node; do
  for fault in missing launcher application installer library path; do
    cat > "$tmp/Dockerfile" <<EOF
FROM ${1:?repository}/$name:${2:?version}
USER root
WORKDIR /tmp/probe
EOF
    case $fault in
      missing) echo 'RUN rm /usr/share/tb-edge/bin/tb-edge.jar' ;;
      path) echo "RUN sed -i 's|^jarfile=.*|jarfile=/not/resolved/*|' /usr/bin/start-$name.sh" ;;
      *)
        case $fault in
          launcher) target=org/springframework/boot/loader/launch/PropertiesLauncher.class ;;
          application) target=BOOT-INF/classes/tech/nodeforia/server/TbEdgeApplication.class ;;
          installer) target=BOOT-INF/classes/tech/nodeforia/server/TbEdgeInstallApplication.class ;;
          library) target='BOOT-INF/lib/spring-boot-[0-9]*.jar' ;;
        esac
        echo "RUN jar xf /usr/share/tb-edge/bin/tb-edge.jar && rm $target && jar cMf0 /usr/share/tb-edge/bin/tb-edge.jar ."
        ;;
    esac >> "$tmp/Dockerfile"
    scripts="/usr/bin/start-$name.sh"
    if [[ $name == tb-edge ]]; then scripts+=" /usr/bin/install-tb-edge.sh"; fi
    echo "RUN bash /usr/bin/verify-edge.sh $scripts" >> "$tmp/Dockerfile"
    if docker build --progress=plain "$tmp" > "$tmp/log" 2>&1 || ! grep -q 'Invalid Edge package:' "$tmp/log"; then
      tail -20 "$tmp/log"
      exit 1
    fi
    echo "Rejected $name $fault"
  done
done
