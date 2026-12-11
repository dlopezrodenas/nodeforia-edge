// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.ws.notification.sub;


import lombok.Getter;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.service.subscription.TbSubscription;
import tech.nodeforia.server.service.subscription.TbSubscriptionType;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;

@Getter
public abstract class AbstractNotificationSubscription<T> extends TbSubscription<T> {

    protected final AtomicInteger sequence = new AtomicInteger();
    protected final AtomicInteger totalUnreadCounter = new AtomicInteger();

    public AbstractNotificationSubscription(String serviceId, String sessionId, int subscriptionId, TenantId tenantId, EntityId entityId, TbSubscriptionType type, BiConsumer<TbSubscription<T>, T> updateProcessor) {
        super(serviceId, sessionId, subscriptionId, tenantId, entityId, type, updateProcessor);
    }

}
