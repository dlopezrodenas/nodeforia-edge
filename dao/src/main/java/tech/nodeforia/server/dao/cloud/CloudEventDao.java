// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.cloud;

import tech.nodeforia.server.common.data.cloud.CloudEventType;
import tech.nodeforia.server.common.data.edge.EdgeEventActionType;

import java.util.UUID;

public interface CloudEventDao extends TsKvCloudEventDao {

    long countEventsByTenantIdAndEntityIdAndActionAndTypeAndStartTimeAndEndTime(UUID tenantId,
                                                                                UUID entityId,
                                                                                CloudEventType cloudEventType,
                                                                                EdgeEventActionType cloudEventAction,
                                                                                Long startTime,
                                                                                Long endTime);

}
