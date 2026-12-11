// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.solutions.data.emulator;

import com.google.common.util.concurrent.FutureCallback;
import lombok.Builder;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.nullness.qual.Nullable;
import tech.nodeforia.rule.engine.api.AttributesSaveRequest;
import tech.nodeforia.server.cluster.TbClusterService;
import tech.nodeforia.server.common.data.AttributeScope;
import tech.nodeforia.server.common.data.Device;
import tech.nodeforia.server.common.data.kv.LongDataEntry;
import tech.nodeforia.server.common.msg.queue.ServiceType;
import tech.nodeforia.server.common.msg.queue.TopicPartitionInfo;
import tech.nodeforia.server.gen.transport.TransportProtos;
import tech.nodeforia.server.queue.common.TbProtoQueueMsg;
import tech.nodeforia.server.queue.discovery.PartitionService;
import tech.nodeforia.server.queue.discovery.TbServiceInfoProvider;
import tech.nodeforia.server.queue.provider.TbQueueProducerProvider;
import tech.nodeforia.server.service.solutions.data.definition.EmulatorDefinition;
import tech.nodeforia.server.service.state.DefaultDeviceStateService;
import tech.nodeforia.server.service.telemetry.TelemetrySubscriptionService;

import java.util.UUID;
import java.util.concurrent.ExecutorService;

@Slf4j
public class DeviceEmulatorLauncher extends AbstractEmulatorLauncher<Device> {

    @Builder
    public DeviceEmulatorLauncher(Device entity,
                                  EmulatorDefinition emulatorDefinition,
                                  ExecutorService oldTelemetryExecutor,
                                  TbClusterService tbClusterService,
                                  PartitionService partitionService,
                                  TbQueueProducerProvider tbQueueProducerProvider,
                                  TbServiceInfoProvider serviceInfoProvider,
                                  TelemetrySubscriptionService tsSubService) throws Exception {
        super(entity, emulatorDefinition, oldTelemetryExecutor, tbClusterService, partitionService, tbQueueProducerProvider, serviceInfoProvider, tsSubService);
    }

    @Override
    protected void postProcessEntity(Device entity) {
        if (this.emulatorDefinition.getActivityPeriodInMillis() > 0) {
            tsSubService.saveAttributes(AttributesSaveRequest.builder()
                    .tenantId(entity.getTenantId())
                    .entityId(entity.getId())
                    .scope(AttributeScope.SERVER_SCOPE)
                    .entry(new LongDataEntry(DefaultDeviceStateService.INACTIVITY_TIMEOUT, this.emulatorDefinition.getActivityPeriodInMillis()))
                    .callback(new FutureCallback<>() {
                        @Override
                        public void onSuccess(@Nullable Void unused) {
                            TopicPartitionInfo tpi = partitionService.resolve(ServiceType.TB_CORE, entity.getTenantId(), entity.getId());
                            UUID sessionId = UUID.randomUUID();
                            TransportProtos.TransportToDeviceActorMsg msg = TransportProtos.TransportToDeviceActorMsg.newBuilder()
                                    .setSessionInfo(TransportProtos.SessionInfoProto.newBuilder()
                                            .setSessionIdMSB(sessionId.getMostSignificantBits())
                                            .setSessionIdLSB(sessionId.getLeastSignificantBits())
                                            .setDeviceIdMSB(entity.getId().getId().getMostSignificantBits())
                                            .setDeviceIdLSB(entity.getId().getId().getLeastSignificantBits())
                                            .setDeviceProfileIdMSB(entity.getId().getId().getMostSignificantBits())
                                            .setDeviceProfileIdLSB(entity.getId().getId().getLeastSignificantBits())
                                            .setDeviceName(entity.getName())
                                            .setDeviceType(entity.getType())
                                            .setTenantIdMSB(entity.getTenantId().getId().getMostSignificantBits())
                                            .setTenantIdLSB(entity.getTenantId().getId().getLeastSignificantBits())
                                            .setNodeId(serviceInfoProvider.getServiceId())
                                            .build())
                                    .setSubscriptionInfo(TransportProtos.SubscriptionInfoProto.newBuilder().setLastActivityTime(System.currentTimeMillis()).build())
                                    .build();
                            tbQueueProducerProvider.getTbCoreMsgProducer().send(tpi,
                                    new TbProtoQueueMsg<>(entity.getUuidId(),
                                            TransportProtos.ToCoreMsg.newBuilder().setToDeviceActorMsg(msg).build()), EMPTY_CALLBACK
                            );
                        }

                        @Override
                        public void onFailure(Throwable throwable) {
                        }
                    })
                    .build());
        }
    }
}
