// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.rule.engine.data;

import lombok.Data;
import tech.nodeforia.server.common.data.relation.EntitySearchDirection;

import java.util.List;

@Data
public class DeviceRelationsQuery {
    private EntitySearchDirection direction;
    private int maxLevel = 1;
    private String relationType;
    private List<String> deviceTypes;
    private boolean fetchLastLevelOnly;
}
