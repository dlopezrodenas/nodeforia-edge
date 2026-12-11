// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.cf;

import com.google.common.util.concurrent.ListenableFuture;
import tech.nodeforia.server.actors.calculatedField.CalculatedFieldTelemetryMsg;
import tech.nodeforia.server.common.data.cf.configuration.Argument;
import tech.nodeforia.server.common.data.cf.configuration.aggregation.AggMetric;
import tech.nodeforia.server.common.data.id.CalculatedFieldId;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.msg.queue.TbCallback;
import tech.nodeforia.server.service.cf.ctx.CalculatedFieldEntityCtxId;
import tech.nodeforia.server.service.cf.ctx.state.ArgumentEntry;
import tech.nodeforia.server.service.cf.ctx.state.CalculatedFieldCtx;
import tech.nodeforia.server.service.cf.ctx.state.aggregation.single.AggIntervalEntry;
import tech.nodeforia.server.service.cf.ctx.state.propagation.PropagationArgumentEntry;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface CalculatedFieldProcessingService {

    ListenableFuture<Map<String, ArgumentEntry>> fetchArguments(CalculatedFieldCtx ctx, EntityId entityId);

    Map<String, ArgumentEntry> fetchDynamicArgsFromDb(CalculatedFieldCtx ctx, EntityId entityId);

    Optional<PropagationArgumentEntry> fetchPropagationArgumentFromDb(CalculatedFieldCtx ctx, EntityId entityId);

    List<EntityId> fetchRelatedEntities(CalculatedFieldCtx ctx, EntityId entityId);

    Map<String, ArgumentEntry> fetchArgsFromDb(TenantId tenantId, EntityId entityId, Map<String, Argument> arguments);

    void processResult(TenantId tenantId, EntityId entityId, String cfName, CalculatedFieldResult result, List<CalculatedFieldId> cfIds, TbCallback callback);

    ArgumentEntry fetchMetricDuringInterval(TenantId tenantId, EntityId entityId, String argKey, AggMetric metric, AggIntervalEntry interval);

    void pushMsgToLinks(CalculatedFieldTelemetryMsg msg, List<CalculatedFieldEntityCtxId> linkedCalculatedFields, TbCallback callback);

}
