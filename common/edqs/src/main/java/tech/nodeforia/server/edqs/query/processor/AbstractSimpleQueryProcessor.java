// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.edqs.query.processor;

import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.permission.QueryContext;
import tech.nodeforia.server.common.data.query.EntityFilter;
import tech.nodeforia.server.edqs.data.CustomerData;
import tech.nodeforia.server.edqs.data.EntityData;
import tech.nodeforia.server.edqs.query.EdqsQuery;
import tech.nodeforia.server.edqs.repo.TenantRepo;

import java.util.UUID;
import java.util.function.Consumer;

public abstract class AbstractSimpleQueryProcessor<T extends EntityFilter> extends AbstractSingleEntityTypeQueryProcessor<T> {

    private final EntityType entityType;

    public AbstractSimpleQueryProcessor(TenantRepo repo, QueryContext ctx, EdqsQuery query, T filter, EntityType entityType) {
        super(repo, ctx, query, filter);
        this.entityType = entityType;
    }

    @Override
    protected void processCustomerQuery(UUID customerId, Consumer<EntityData<?>> processor) {
        var customerData = (CustomerData) repository.getEntityMap(EntityType.CUSTOMER).get(customerId);
        if (customerData != null) {
            process(customerData.getEntities(entityType), processor);
        }
    }

    @Override
    protected void processAll(Consumer<EntityData<?>> processor) {
        process(repository.getEntitySet(entityType), processor);
    }

    @Override
    protected int getProbableResultSize() {
        return 1024;
    }

}
