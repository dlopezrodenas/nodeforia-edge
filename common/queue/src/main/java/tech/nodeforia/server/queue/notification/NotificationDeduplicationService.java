// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.queue.notification;

import tech.nodeforia.server.common.data.notification.rule.NotificationRule;
import tech.nodeforia.server.common.data.notification.rule.trigger.NotificationRuleTrigger;

public interface NotificationDeduplicationService {

    boolean alreadyProcessed(NotificationRuleTrigger trigger);

    boolean alreadyProcessed(NotificationRuleTrigger trigger, NotificationRule rule);

}
