// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.sync.vc;

import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.sync.vc.request.create.AutoVersionCreateConfig;

import java.util.HashMap;

public class AutoCommitSettings extends HashMap<EntityType, AutoVersionCreateConfig> {

    private static final long serialVersionUID = -5757067601838792059L;

}
