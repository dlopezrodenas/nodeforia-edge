// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.query;

import com.google.common.util.concurrent.ListenableFuture;
import tech.nodeforia.server.common.data.AttributeScope;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.query.AlarmCountQuery;
import tech.nodeforia.server.common.data.query.AlarmData;
import tech.nodeforia.server.common.data.query.AlarmDataQuery;
import tech.nodeforia.server.common.data.query.AvailableEntityKeys;
import tech.nodeforia.server.common.data.query.AvailableEntityKeysV2;
import tech.nodeforia.server.common.data.query.EntityCountQuery;
import tech.nodeforia.server.common.data.query.EntityData;
import tech.nodeforia.server.common.data.query.EntityDataQuery;
import tech.nodeforia.server.service.security.model.SecurityUser;

import java.util.Set;

public interface EntityQueryService {

    long countEntitiesByQuery(SecurityUser securityUser, EntityCountQuery query);

    PageData<EntityData> findEntityDataByQuery(SecurityUser securityUser, EntityDataQuery query);

    PageData<AlarmData> findAlarmDataByQuery(SecurityUser securityUser, AlarmDataQuery query);

    long countAlarmsByQuery(SecurityUser securityUser, AlarmCountQuery query);

    ListenableFuture<AvailableEntityKeys> getKeysByQuery(SecurityUser securityUser, TenantId tenantId, EntityDataQuery query,
                                                         boolean isTimeseries, boolean isAttributes, AttributeScope scope);

    ListenableFuture<AvailableEntityKeysV2> findAvailableEntityKeysByQuery(SecurityUser securityUser, EntityDataQuery query,
                                                                           boolean includeTimeseries, boolean includeAttributes,
                                                                           Set<AttributeScope> scopes, boolean includeSamples);

}
