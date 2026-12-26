// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.cloud;

import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.MoreExecutors;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.server.common.data.cloud.CloudEventType;
import tech.nodeforia.server.common.data.edge.EdgeEventActionType;
import tech.nodeforia.server.common.data.id.SectionId;
import tech.nodeforia.server.common.data.section.SectionSyncPayload;
import tech.nodeforia.server.common.msg.queue.TbCallback;
import tech.nodeforia.server.dao.cloud.CloudEventService;
import tech.nodeforia.server.gen.transport.TransportProtos;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class SectionCloudNotificationTest {

    @Test
    void queuesSectionNotificationUsingPayloadIdWithoutAnEntityHeader() {
        var service = new DefaultCloudNotificationService();
        var events = mock(CloudEventService.class);
        var callback = mock(TbCallback.class);
        ReflectionTestUtils.setField(service, "cloudEventService", events);
        ReflectionTestUtils.setField(service, "dbCallBackExecutor", MoreExecutors.newDirectExecutorService());
        given(events.saveAsync(any())).willReturn(Futures.immediateVoidFuture());
        var payload = new SectionSyncPayload();
        payload.setId(new SectionId(UUID.randomUUID()));
        payload.setVersion(5L);
        var notification = TransportProtos.CloudNotificationMsgProto.newBuilder()
                .setTenantIdMSB(1).setTenantIdLSB(2)
                .setCloudEventType("SECTION").setCloudEventAction("DELETED")
                .setEntityBody(JacksonUtil.toString(payload)).build();
        service.pushNotificationToCloud(notification, callback);
        verify(events).saveAsync(argThat(event -> event.getType() == CloudEventType.SECTION
                && event.getAction() == EdgeEventActionType.DELETED
                && payload.getId().getId().equals(event.getEntityId())
                && event.getEntityBody().path("version").asLong() == 5
                && event.getEntityBody().path("deleted").asBoolean()));
        verify(callback).onSuccess();
    }
}
