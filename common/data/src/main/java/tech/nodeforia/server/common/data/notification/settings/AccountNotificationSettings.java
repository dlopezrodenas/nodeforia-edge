// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.notification.settings;

import lombok.Data;
import tech.nodeforia.server.common.data.id.UserId;
import tech.nodeforia.server.common.data.notification.NotificationDeliveryMethod;

import java.util.Set;

@Data
public class AccountNotificationSettings {

    private UserId userId;
    private Set<NotificationDeliveryMethod> allowedNotifications;

}
