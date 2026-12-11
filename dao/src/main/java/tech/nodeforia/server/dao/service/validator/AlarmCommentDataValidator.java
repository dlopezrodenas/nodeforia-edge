// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.service.validator;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import tech.nodeforia.server.common.data.alarm.AlarmComment;
import tech.nodeforia.server.common.data.alarm.AlarmCommentType;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.dao.alarm.AlarmCommentDao;
import tech.nodeforia.server.dao.service.DataValidator;
import tech.nodeforia.server.exception.DataValidationException;

@Component
@AllArgsConstructor
public class AlarmCommentDataValidator extends DataValidator<AlarmComment> {

    private final AlarmCommentDao alarmCommentDao;

    @Override
    protected void validateDataImpl(TenantId tenantId, AlarmComment alarmComment) {
        if (alarmComment.getComment() == null) {
            throw new DataValidationException("Alarm comment should be specified!");
        }
        if (alarmComment.getAlarmId() == null) {
            throw new DataValidationException("Alarm id should be specified!");
        }
    }

    @Override
    protected AlarmComment validateUpdate(TenantId tenantId, AlarmComment alarmComment) {
        AlarmComment oldAlarmComment = null;
        if (alarmComment.getId() != null) {
            oldAlarmComment = alarmCommentDao.findAlarmCommentById(tenantId, alarmComment.getId().getId());
            if (oldAlarmComment == null) {
                throw new DataValidationException("Can't update non existing alarm comment!");
            }
            if (oldAlarmComment.getType() == AlarmCommentType.SYSTEM) {
                throw new DataValidationException("System alarm comment can't be updated!");
            }
        }
        return oldAlarmComment;
    }

}
