// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.msg.edqs;

import com.google.common.util.concurrent.ListenableFuture;
import tech.nodeforia.server.common.data.edqs.query.EdqsRequest;
import tech.nodeforia.server.common.data.edqs.query.EdqsResponse;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.TenantId;

public interface EdqsApiService {

    ListenableFuture<EdqsResponse> processRequest(TenantId tenantId, CustomerId customerId, EdqsRequest request);

    boolean isSupported();

}
