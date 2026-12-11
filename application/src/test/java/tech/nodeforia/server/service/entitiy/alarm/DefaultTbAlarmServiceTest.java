// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.entitiy.alarm;

import com.datastax.oss.driver.api.core.uuid.Uuids;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.server.cluster.TbClusterService;
import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.common.data.alarm.Alarm;
import tech.nodeforia.server.common.data.alarm.AlarmApiCallResult;
import tech.nodeforia.server.common.data.alarm.AlarmComment;
import tech.nodeforia.server.common.data.alarm.AlarmCommentType;
import tech.nodeforia.server.common.data.alarm.AlarmInfo;
import tech.nodeforia.server.common.data.audit.ActionType;
import tech.nodeforia.server.common.data.exception.ThingsboardException;
import tech.nodeforia.server.common.data.id.AlarmId;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.DeviceId;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.id.UserId;
import tech.nodeforia.server.dao.alarm.AlarmService;
import tech.nodeforia.server.dao.asset.AssetProfileService;
import tech.nodeforia.server.dao.asset.AssetService;
import tech.nodeforia.server.dao.customer.CustomerService;
import tech.nodeforia.server.dao.device.DeviceProfileService;
import tech.nodeforia.server.dao.device.DeviceService;
import tech.nodeforia.server.dao.edge.EdgeService;
import tech.nodeforia.server.dao.entity.EntityService;
import tech.nodeforia.server.dao.tenant.TenantService;
import tech.nodeforia.server.service.entitiy.TbLogEntityActionService;
import tech.nodeforia.server.service.security.permission.AccessControlService;
import tech.nodeforia.server.service.sync.vc.EntitiesVersionControlService;
import tech.nodeforia.server.service.telemetry.AlarmSubscriptionService;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static tech.nodeforia.server.common.data.alarm.AlarmCommentSubType.ASSIGNED_TO_USER;
import static tech.nodeforia.server.common.data.alarm.AlarmCommentSubType.UNASSIGNED_BY_USER;
import static tech.nodeforia.server.common.data.alarm.AlarmCommentSubType.UNASSIGNED_FROM_DELETED_USER;

@SpringJUnitConfig(DefaultTbAlarmService.class)
class DefaultTbAlarmServiceTest {

    @MockitoBean
    TbLogEntityActionService logEntityActionService;
    @MockitoBean
    EdgeService edgeService;
    @MockitoBean
    AlarmService alarmService;
    @MockitoBean
    TbAlarmCommentService alarmCommentService;
    @MockitoBean
    AlarmSubscriptionService alarmSubscriptionService;
    @MockitoBean
    CustomerService customerService;
    @MockitoBean
    TbClusterService tbClusterService;
    @MockitoBean
    EntitiesVersionControlService vcService;
    @MockitoBean
    AccessControlService accessControlService;
    @MockitoBean
    TenantService tenantService;
    @MockitoBean
    AssetService assetService;
    @MockitoBean
    DeviceService deviceService;
    @MockitoBean
    AssetProfileService assetProfileService;
    @MockitoBean
    DeviceProfileService deviceProfileService;
    @MockitoBean
    EntityService entityService;

    @Autowired
    DefaultTbAlarmService service;

    TenantId tenantId = TenantId.fromUUID(Uuids.timeBased());
    CustomerId customerId = new CustomerId(Uuids.timeBased());

    @Test
    void testSave() throws ThingsboardException {
        var alarm = new AlarmInfo();
        when(alarmSubscriptionService.createAlarm(any())).thenReturn(AlarmApiCallResult.builder()
                .successful(true)
                .modified(true)
                .alarm(alarm)
                .build());
        service.save(alarm, new User());

        verify(logEntityActionService).logEntityAction(any(), any(), any(), any(), eq(ActionType.ADDED), any());
        verify(alarmSubscriptionService).createAlarm(any());
    }

    @Test
    void testAck() throws ThingsboardException {
        var alarm = new Alarm();
        when(alarmSubscriptionService.acknowledgeAlarm(any(), any(), anyLong()))
                .thenReturn(AlarmApiCallResult.builder().successful(true).modified(true).alarm(new AlarmInfo()).build());
        service.ack(alarm, new User(new UserId(UUID.randomUUID())));

        verify(alarmCommentService).saveAlarmComment(any(), any(), any());
        verify(logEntityActionService).logEntityAction(any(), any(), any(), any(), eq(ActionType.ALARM_ACK), any());
        verify(alarmSubscriptionService).acknowledgeAlarm(any(), any(), anyLong());
    }

    @Test
    void testClear() throws ThingsboardException {
        var alarm = new Alarm();
        alarm.setAcknowledged(true);
        when(alarmSubscriptionService.clearAlarm(any(), any(), anyLong(), any()))
                .thenReturn(AlarmApiCallResult.builder().successful(true).cleared(true).alarm(new AlarmInfo()).build());
        service.clear(alarm, new User(new UserId(UUID.randomUUID())));

        verify(alarmCommentService).saveAlarmComment(any(), any(), any());
        verify(logEntityActionService).logEntityAction(any(), any(), any(), any(), eq(ActionType.ALARM_CLEAR), any());
        verify(alarmSubscriptionService).clearAlarm(any(), any(), anyLong(), any());
    }

    @Test
    void testDelete_deleteApiReturnsTrue_shouldLogActionAndReturnTrue() {
        // GIVEN
        var alarmOriginator = new DeviceId(Uuids.timeBased());

        var alarm = new Alarm(new AlarmId(Uuids.timeBased()));
        alarm.setTenantId(tenantId);
        alarm.setCustomerId(customerId);
        alarm.setOriginator(alarmOriginator);

        var user = new User();

        when(alarmSubscriptionService.deleteAlarm(tenantId, alarm.getId())).thenReturn(true);

        // WHEN
        boolean actual = service.delete(alarm, user);

        assertThat(actual).isTrue();
        verify(logEntityActionService).logEntityAction(tenantId, alarmOriginator, alarm, alarm.getCustomerId(), ActionType.ALARM_DELETE, user, alarm.getId());
        verify(alarmSubscriptionService).deleteAlarm(tenantId, alarm.getId());
    }

    @Test
    void testDelete_deleteApiReturnsFalse_shouldNotLogActionAndReturnFalse() {
        // GIVEN
        var alarm = new Alarm(new AlarmId(Uuids.timeBased()));
        alarm.setTenantId(tenantId);

        var user = new User();

        // WHEN
        boolean actual = service.delete(alarm, user);

        assertThat(actual).isFalse();
        verifyNoInteractions(logEntityActionService);
        verify(alarmSubscriptionService).deleteAlarm(tenantId, alarm.getId());
    }

    @Test
    void testDelete_deleteApiThrowsException_shouldLogFailedActionAndRethrow() {
        // GIVEN
        var alarmOriginator = new DeviceId(Uuids.timeBased());

        var alarm = new Alarm(new AlarmId(Uuids.timeBased()));
        alarm.setTenantId(tenantId);
        alarm.setOriginator(alarmOriginator);

        var user = new User();

        var exception = new RuntimeException("failed to delete alarm");

        when(alarmSubscriptionService.deleteAlarm(tenantId, alarm.getId())).thenThrow(exception);

        // WHEN-THEN
        assertThatThrownBy(() -> service.delete(alarm, user))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("failed to delete alarm");

        verify(logEntityActionService).logEntityAction(tenantId, new DeviceId(EntityId.NULL_UUID), ActionType.ALARM_DELETE, user, exception, alarm.getId());
        verify(alarmSubscriptionService).deleteAlarm(tenantId, alarm.getId());
    }

    @Test
    void testUnassignAlarm() throws ThingsboardException {
        AlarmInfo alarm = new AlarmInfo();
        alarm.setId(new AlarmId(UUID.randomUUID()));
        when(alarmSubscriptionService.unassignAlarm(any(), any(), anyLong()))
                .thenReturn(AlarmApiCallResult.builder().successful(true).modified(true).alarm(alarm).build());

        User user = new User();
        user.setEmail("testEmail@gmail.com");
        user.setId(new UserId(UUID.randomUUID()));
        service.unassign(new Alarm(), 0L, user);

        ObjectNode commentNode = JacksonUtil.newObjectNode();
        commentNode.put("text", String.format(UNASSIGNED_BY_USER.getText(), user.getTitle()));
        commentNode.put("subtype", UNASSIGNED_BY_USER.name());
        commentNode.put("userName", user.getTitle());

        AlarmComment expectedAlarmComment = AlarmComment.builder()
                .alarmId(alarm.getId())
                .type(AlarmCommentType.SYSTEM)
                .comment(commentNode)
                .build();

        verify(alarmCommentService).saveAlarmComment(eq(alarm), eq(expectedAlarmComment), eq(user));
    }

    @Test
    void testUnassignDeletedUserAlarms() throws ThingsboardException {
        AlarmInfo alarm = new AlarmInfo();
        alarm.setId(new AlarmId(UUID.randomUUID()));

        when(alarmSubscriptionService.unassignAlarm(any(), any(), anyLong()))
                .thenReturn(AlarmApiCallResult.builder().successful(true).modified(true).alarm(alarm).build());

        User user = new User();
        user.setEmail("testEmail@gmail.com");
        user.setId(new UserId(UUID.randomUUID()));
        service.unassignDeletedUserAlarms(tenantId, user.getId(), user.getTitle(), List.of(alarm.getUuidId()), System.currentTimeMillis());

        ObjectNode commentNode = JacksonUtil.newObjectNode();
        commentNode.put("text", String.format(UNASSIGNED_FROM_DELETED_USER.getText(), user.getTitle()));
        commentNode.put("subtype", UNASSIGNED_FROM_DELETED_USER.name());
        commentNode.put("userName", user.getTitle());

        AlarmComment expectedAlarmComment = AlarmComment.builder()
                .alarmId(alarm.getId())
                .type(AlarmCommentType.SYSTEM)
                .comment(commentNode)
                .build();

        verify(alarmCommentService).saveAlarmComment(eq(alarm), eq(expectedAlarmComment), eq(null));
    }

}
