// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.notification.rule.trigger;

import lombok.Builder;
import lombok.Data;
import tech.nodeforia.server.common.data.housekeeper.HousekeeperTask;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.notification.rule.trigger.config.NotificationRuleTriggerType;

import java.io.Serial;

@Data
@Builder
public class TaskProcessingFailureTrigger implements NotificationRuleTrigger {

    @Serial
    private static final long serialVersionUID = 5606203770553105345L;

    private final HousekeeperTask task;
    private final int attempt;
    private final Throwable error;

    @Override
    public NotificationRuleTriggerType getType() {
        return NotificationRuleTriggerType.TASK_PROCESSING_FAILURE;
    }

    @Override
    public TenantId getTenantId() {
        return task.getTenantId();
    }

    @Override
    public EntityId getOriginatorEntityId() {
        return task.getEntityId();
    }

}
