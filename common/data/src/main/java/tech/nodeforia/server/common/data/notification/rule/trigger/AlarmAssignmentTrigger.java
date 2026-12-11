// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.notification.rule.trigger;

import lombok.Builder;
import lombok.Data;
import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.common.data.alarm.AlarmInfo;
import tech.nodeforia.server.common.data.audit.ActionType;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.notification.rule.trigger.config.NotificationRuleTriggerType;

@Data
@Builder
public class AlarmAssignmentTrigger implements NotificationRuleTrigger {

    private final TenantId tenantId;
    private final AlarmInfo alarmInfo;
    private final ActionType actionType;
    private final User user;

    @Override
    public EntityId getOriginatorEntityId() {
        return alarmInfo.getOriginator();
    }

    @Override
    public NotificationRuleTriggerType getType() {
        return NotificationRuleTriggerType.ALARM_ASSIGNMENT;
    }

}
