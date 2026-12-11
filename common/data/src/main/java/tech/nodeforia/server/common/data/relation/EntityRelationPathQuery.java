// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.relation;

import tech.nodeforia.server.common.data.id.EntityId;

import java.util.List;

public record EntityRelationPathQuery(EntityId rootEntityId, List<RelationPathLevel> levels) {

}
