// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.entity;

import tech.nodeforia.server.common.data.EntityType;

public interface EntityServiceRegistry {

    EntityDaoService getServiceByEntityType(EntityType entityType);

}
