// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.edqs.data;

import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.relation.RelationTypeGroup;

import java.util.UUID;

public record RelationData(UUID fromId, EntityType fromType, UUID toId, EntityType toType, String type,
                           RelationTypeGroup typeGroup) {

}
