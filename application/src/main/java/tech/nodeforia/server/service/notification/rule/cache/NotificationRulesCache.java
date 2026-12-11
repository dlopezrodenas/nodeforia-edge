// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.notification.rule.cache;

import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.notification.rule.NotificationRule;
import tech.nodeforia.server.common.data.notification.rule.trigger.config.NotificationRuleTriggerType;

import java.util.List;

public interface NotificationRulesCache {

    List<NotificationRule> getEnabled(TenantId tenantId, NotificationRuleTriggerType triggerType);

}
