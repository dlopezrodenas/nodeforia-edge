// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.alarm;

import com.google.common.util.concurrent.ListenableFuture;
import tech.nodeforia.server.common.data.alarm.AlarmComment;
import tech.nodeforia.server.common.data.alarm.AlarmCommentInfo;
import tech.nodeforia.server.common.data.id.AlarmCommentId;
import tech.nodeforia.server.common.data.id.AlarmId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.page.PageLink;

public interface AlarmCommentService {

    AlarmComment createOrUpdateAlarmComment(TenantId tenantId, AlarmComment alarmComment);

    AlarmComment saveAlarmComment(TenantId tenantId, AlarmComment alarmComment);

    PageData<AlarmCommentInfo> findAlarmComments(TenantId tenantId, AlarmId alarmId, PageLink pageLink);

    ListenableFuture<AlarmComment> findAlarmCommentByIdAsync(TenantId tenantId, AlarmCommentId alarmCommentId);

    AlarmComment findAlarmCommentById(TenantId tenantId, AlarmCommentId alarmCommentId);

}
