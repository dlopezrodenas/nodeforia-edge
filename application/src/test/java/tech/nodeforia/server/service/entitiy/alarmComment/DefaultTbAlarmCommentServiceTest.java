// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.entitiy.alarmComment;

import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import tech.nodeforia.server.cluster.TbClusterService;
import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.common.data.alarm.Alarm;
import tech.nodeforia.server.common.data.alarm.AlarmComment;
import tech.nodeforia.server.common.data.alarm.AlarmCommentType;
import tech.nodeforia.server.common.data.audit.ActionType;
import tech.nodeforia.server.common.data.exception.ThingsboardException;
import tech.nodeforia.server.common.data.id.AlarmId;
import tech.nodeforia.server.common.data.id.UserId;
import tech.nodeforia.server.dao.alarm.AlarmCommentService;
import tech.nodeforia.server.dao.alarm.AlarmService;
import tech.nodeforia.server.dao.asset.AssetProfileService;
import tech.nodeforia.server.dao.asset.AssetService;
import tech.nodeforia.server.dao.customer.CustomerService;
import tech.nodeforia.server.dao.device.DeviceProfileService;
import tech.nodeforia.server.dao.device.DeviceService;
import tech.nodeforia.server.dao.entity.EntityService;
import tech.nodeforia.server.dao.tenant.TenantService;
import tech.nodeforia.server.service.entitiy.TbLogEntityActionService;
import tech.nodeforia.server.service.entitiy.alarm.DefaultTbAlarmCommentService;
import tech.nodeforia.server.service.executors.DbCallbackExecutorService;
import tech.nodeforia.server.service.security.permission.AccessControlService;
import tech.nodeforia.server.service.telemetry.AlarmSubscriptionService;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Slf4j
@RunWith(SpringRunner.class)
@ContextConfiguration(classes = DefaultTbAlarmCommentService.class)
@TestPropertySource(properties = {
        "server.log_controller_error_stack_trace=false"
})
public class DefaultTbAlarmCommentServiceTest {

    @MockitoBean
    protected DbCallbackExecutorService dbExecutor;
    @MockitoBean
    protected TbLogEntityActionService logEntityActionService;
    @MockitoBean
    protected AlarmService alarmService;
    @MockitoBean
    protected AlarmCommentService alarmCommentService;
    @MockitoBean
    protected AlarmSubscriptionService alarmSubscriptionService;
    @MockitoBean
    protected CustomerService customerService;
    @MockitoBean
    protected TbClusterService tbClusterService;
    @MockitoBean
    private AccessControlService accessControlService;
    @MockitoBean
    private TenantService tenantService;
    @MockitoBean
    private AssetService assetService;
    @MockitoBean
    private DeviceService deviceService;
    @MockitoBean
    private AssetProfileService assetProfileService;
    @MockitoBean
    private DeviceProfileService deviceProfileService;
    @MockitoBean
    private EntityService entityService;
    @MockitoSpyBean
    DefaultTbAlarmCommentService service;

    @Test
    public void testSave() throws ThingsboardException {
        var alarm = new Alarm();
        var alarmComment = new AlarmComment();
        when(alarmCommentService.createOrUpdateAlarmComment(Mockito.any(), eq(alarmComment))).thenReturn(alarmComment);
        service.saveAlarmComment(alarm, alarmComment, new User());

        verify(logEntityActionService, times(1)).logEntityAction(any(), any(), any(), any(), eq(ActionType.ADDED_COMMENT), any(), any());
    }

    @Test
    public void testDelete() throws ThingsboardException {
        var alarmId = new AlarmId(UUID.randomUUID());
        var alarmComment = new AlarmComment();
        alarmComment.setAlarmId(alarmId);
        alarmComment.setUserId(new UserId(UUID.randomUUID()));
        alarmComment.setType(AlarmCommentType.OTHER);

        when(alarmCommentService.saveAlarmComment(Mockito.any(), eq(alarmComment))).thenReturn(alarmComment);
        service.deleteAlarmComment(new Alarm(alarmId), alarmComment, new User());

        verify(logEntityActionService, times(1)).logEntityAction(any(), any(), any(), any(), eq(ActionType.DELETED_COMMENT), any(), any());
    }

    @Test
    public void testShouldNotDeleteSystemComment() {
        var alarmId = new AlarmId(UUID.randomUUID());
        var alarmComment = new AlarmComment();
        alarmComment.setAlarmId(alarmId);
        alarmComment.setType(AlarmCommentType.SYSTEM);

        assertThatThrownBy(() -> service.deleteAlarmComment(new Alarm(alarmId), alarmComment, new User()))
                .isInstanceOf(ThingsboardException.class)
                .hasMessageContaining("System comment could not be deleted");
    }
}