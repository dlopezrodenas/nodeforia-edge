// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.rule.engine.api;

import tech.nodeforia.server.common.data.id.RpcId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.rpc.Rpc;
import tech.nodeforia.server.common.msg.TbMsg;

import java.util.UUID;
import java.util.function.Consumer;

/**
 * Created by ashvayka on 02.04.18.
 */
public interface RuleEngineRpcService {

    void sendRpcReplyToDevice(String serviceId, UUID sessionId, int requestId, String body);

    void sendRpcRequestToDevice(RuleEngineDeviceRpcRequest request, Consumer<RuleEngineDeviceRpcResponse> consumer);

    void sendRestApiCallReply(String serviceId, UUID requestId, TbMsg msg);

    Rpc findRpcById(TenantId tenantId, RpcId id);
}
