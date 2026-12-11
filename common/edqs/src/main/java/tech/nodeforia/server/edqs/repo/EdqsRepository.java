// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.edqs.repo;

import tech.nodeforia.server.common.data.edqs.EdqsEvent;
import tech.nodeforia.server.common.data.edqs.query.QueryResult;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.query.EntityCountQuery;
import tech.nodeforia.server.common.data.query.EntityDataQuery;

import java.util.function.Predicate;

public interface EdqsRepository {

    void processEvent(EdqsEvent event);

    long countEntitiesByQuery(TenantId tenantId, CustomerId customerId, EntityCountQuery query, boolean ignorePermissionCheck);

    PageData<QueryResult> findEntityDataByQuery(TenantId tenantId, CustomerId customerId, EntityDataQuery query, boolean ignorePermissionCheck);

    void clearIf(Predicate<TenantId> predicate);

    void clear();

}
