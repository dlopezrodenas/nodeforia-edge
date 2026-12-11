// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.notification.channels;

import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.notification.NotificationDeliveryMethod;
import tech.nodeforia.server.common.data.notification.targets.NotificationRecipient;
import tech.nodeforia.server.common.data.notification.template.DeliveryMethodNotificationTemplate;
import tech.nodeforia.server.service.notification.NotificationProcessingContext;

public interface NotificationChannel<R extends NotificationRecipient, T extends DeliveryMethodNotificationTemplate> {

    void sendNotification(R recipient, T processedTemplate, NotificationProcessingContext ctx) throws Exception;

    void check(TenantId tenantId) throws Exception;

    NotificationDeliveryMethod getDeliveryMethod();

}
