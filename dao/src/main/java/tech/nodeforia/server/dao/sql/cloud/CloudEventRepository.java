// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.sql.cloud;

import tech.nodeforia.server.dao.model.sql.CloudEventEntity;

import java.util.UUID;

public interface CloudEventRepository extends BaseCloudEventRepository<CloudEventEntity, UUID> {

}
