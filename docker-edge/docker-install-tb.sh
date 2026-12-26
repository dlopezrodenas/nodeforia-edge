#!/bin/bash
#
# SPDX-FileCopyrightText: Copyright The Thingsboard Authors
# SPDX-FileCopyrightText: Copyright The NodeForIA Authors
# SPDX-License-Identifier: Apache-2.0
#

set -e

cd -- "$(dirname -- "${BASH_SOURCE[0]}")"
source ./compose-utils.sh
prepareCompose "$@"
services=$(additionalStartupServices)
read -ra startup <<< "$services"
checkFolders --create
"${COMPOSE[@]}" up -d "${startup[@]}"
"${COMPOSE[@]}" run --no-deps --rm -e INSTALL_TB_EDGE=true tb-edge1
