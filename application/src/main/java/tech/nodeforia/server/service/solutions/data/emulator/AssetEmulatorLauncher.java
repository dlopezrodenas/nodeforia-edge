// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.solutions.data.emulator;

import lombok.Builder;
import lombok.extern.slf4j.Slf4j;
import tech.nodeforia.server.cluster.TbClusterService;
import tech.nodeforia.server.common.data.asset.Asset;
import tech.nodeforia.server.queue.discovery.PartitionService;
import tech.nodeforia.server.queue.discovery.TbServiceInfoProvider;
import tech.nodeforia.server.queue.provider.TbQueueProducerProvider;
import tech.nodeforia.server.service.solutions.data.definition.EmulatorDefinition;
import tech.nodeforia.server.service.telemetry.TelemetrySubscriptionService;

import java.util.concurrent.ExecutorService;

@Slf4j
public class AssetEmulatorLauncher extends AbstractEmulatorLauncher<Asset> {

    @Builder
    public AssetEmulatorLauncher(Asset entity, EmulatorDefinition emulatorDefinition, ExecutorService oldTelemetryExecutor, TbClusterService tbClusterService,
                                 PartitionService partitionService,
                                 TbQueueProducerProvider tbQueueProducerProvider,
                                 TbServiceInfoProvider serviceInfoProvider,
                                 TelemetrySubscriptionService tsSubService) throws Exception {
        super(entity, emulatorDefinition, oldTelemetryExecutor, tbClusterService, partitionService, tbQueueProducerProvider, serviceInfoProvider, tsSubService);
    }

}
