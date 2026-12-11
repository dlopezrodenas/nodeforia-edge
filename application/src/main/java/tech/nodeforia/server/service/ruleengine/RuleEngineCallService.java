// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.ruleengine;

import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.msg.TbMsg;
import tech.nodeforia.server.common.msg.queue.TbCallback;
import tech.nodeforia.server.gen.transport.TransportProtos;

import java.util.UUID;
import java.util.function.Consumer;

public interface RuleEngineCallService {

    void processRestApiCallToRuleEngine(TenantId tenantId, UUID requestId, TbMsg request, boolean useQueueFromTbMsg, Consumer<TbMsg> responseConsumer);

    void onQueueMsg(TransportProtos.RestApiCallResponseMsgProto restApiCallResponseMsg, TbCallback callback);
}
