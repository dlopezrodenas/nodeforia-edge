// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.msg.notification;

import tech.nodeforia.server.common.data.notification.rule.trigger.NotificationRuleTrigger;

public interface NotificationRuleProcessor {

    void process(NotificationRuleTrigger trigger);

}
