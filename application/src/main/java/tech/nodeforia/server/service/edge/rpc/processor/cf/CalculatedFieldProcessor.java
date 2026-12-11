// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.edge.rpc.processor.cf;

import com.google.common.util.concurrent.ListenableFuture;
import tech.nodeforia.server.common.data.edge.Edge;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.gen.edge.v1.CalculatedFieldUpdateMsg;
import tech.nodeforia.server.service.edge.rpc.processor.EdgeProcessor;

public interface CalculatedFieldProcessor extends EdgeProcessor {

    ListenableFuture<Void> processCalculatedFieldMsgFromEdge(TenantId tenantId, Edge edge, CalculatedFieldUpdateMsg calculatedFieldUpdateMsg);

}
