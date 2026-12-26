#!/bin/bash
#
# SPDX-FileCopyrightText: Copyright The Thingsboard Authors
# SPDX-FileCopyrightText: Copyright The NodeForIA Authors
# SPDX-License-Identifier: Apache-2.0
#

set -euo pipefail
trap 'echo "Invalid Edge package: $BASH_COMMAND" >&2' ERR
archive=/usr/share/tb-edge/bin/tb-edge.jar
java -version
test -r "$archive"
for script in "$@"; do
  test -x "$script"
  bash -n "$script"
  grep -Fxq "jarfile=$archive" "$script"
  grep -Fq 'java -cp ${jarfile} ' "$script"
  if grep -Eq '\$\{(pkg|project)\.|\*' < <(grep -E 'jarfile=|java -cp|loader.main' "$script"); then
    echo "Invalid Edge package: unresolved path in $script" >&2
    exit 1
  fi
done
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
cd "$work"
jar tf "$archive" > entries
grep -Fxq org/springframework/boot/loader/launch/PropertiesLauncher.class entries
for main in TbEdgeApplication TbEdgeInstallApplication; do
  grep -Fxq "BOOT-INF/classes/tech/nodeforia/server/$main.class" entries
  grep -Fq -- "-Dloader.main=tech.nodeforia.server.$main " "$@"
done
jar xf "$archive" BOOT-INF/classpath.idx
sed -n 's/^- "\(BOOT-INF\/lib\/.*\.jar\)"$/\1/p' BOOT-INF/classpath.idx | sort > required
grep -q '^BOOT-INF/lib/spring-boot-[0-9]' required
grep -q '^BOOT-INF/lib/ui-ngx-' required
grep '^BOOT-INF/lib/.*\.jar$' entries | sort > installed
diff -u required installed
