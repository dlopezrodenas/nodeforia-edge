// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.notification;

import lombok.Data;
import tech.nodeforia.server.common.data.notification.template.DeliveryMethodNotificationTemplate;

import java.util.Collection;
import java.util.Map;

@Data
public class NotificationRequestPreview {

    private Map<NotificationDeliveryMethod, DeliveryMethodNotificationTemplate> processedTemplates;
    private int totalRecipientsCount;
    private Map<String, Integer> recipientsCountByTarget;
    private Collection<String> recipientsPreview;

}
