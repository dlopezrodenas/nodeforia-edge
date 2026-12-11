// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.edge.rpc.processor.entityview;

import com.google.common.util.concurrent.ListenableFuture;
import tech.nodeforia.server.common.data.edge.Edge;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.gen.edge.v1.EntityViewUpdateMsg;
import tech.nodeforia.server.service.edge.rpc.processor.EdgeProcessor;

public interface EntityViewProcessor extends EdgeProcessor {

    ListenableFuture<Void> processEntityViewMsgFromEdge(TenantId tenantId, Edge edge, EntityViewUpdateMsg entityViewUpdateMsg);

}
