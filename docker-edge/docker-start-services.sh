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
checkFolders --create
"${COMPOSE[@]}" up -d
