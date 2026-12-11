// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.cloud;

import com.google.common.util.concurrent.ListenableFuture;
import tech.nodeforia.server.common.data.edge.EdgeSettings;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.gen.edge.v1.DownlinkMsg;

import java.util.List;

public interface DownlinkMessageService {

    ListenableFuture<List<Void>> processDownlinkMsg(TenantId tenantId,
                                                    CustomerId edgeCustomerId,
                                                    DownlinkMsg downlinkMsg,
                                                    EdgeSettings currentEdgeSettings);

}
