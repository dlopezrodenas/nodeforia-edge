// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.notification.rule.trigger;

import tech.nodeforia.server.common.data.notification.info.RuleOriginatedNotificationInfo;
import tech.nodeforia.server.common.data.notification.rule.trigger.NotificationRuleTrigger;
import tech.nodeforia.server.common.data.notification.rule.trigger.config.NotificationRuleTriggerConfig;
import tech.nodeforia.server.common.data.notification.rule.trigger.config.NotificationRuleTriggerType;

public interface NotificationRuleTriggerProcessor<T extends NotificationRuleTrigger, C extends NotificationRuleTriggerConfig> {

    boolean matchesFilter(T trigger, C triggerConfig);

    default boolean matchesClearRule(T trigger, C triggerConfig) {
        return false;
    }

    RuleOriginatedNotificationInfo constructNotificationInfo(T trigger);

    NotificationRuleTriggerType getTriggerType();

}
