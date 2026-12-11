// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.notification;

import tech.nodeforia.server.common.data.id.NotificationRequestId;
import tech.nodeforia.server.common.data.id.TenantId;

public interface NotificationSchedulerService {

    void scheduleNotificationRequest(TenantId tenantId, NotificationRequestId notificationRequestId, long requestTs);

}
