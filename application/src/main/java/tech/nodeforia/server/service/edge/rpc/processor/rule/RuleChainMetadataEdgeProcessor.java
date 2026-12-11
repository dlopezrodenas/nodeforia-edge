// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.edge.rpc.processor.rule;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tech.nodeforia.server.common.data.EdgeUtils;
import tech.nodeforia.server.common.data.edge.EdgeEvent;
import tech.nodeforia.server.common.data.edge.EdgeEventType;
import tech.nodeforia.server.common.data.id.RuleChainId;
import tech.nodeforia.server.common.data.rule.RuleChain;
import tech.nodeforia.server.common.data.rule.RuleChainMetaData;
import tech.nodeforia.server.gen.edge.v1.DownlinkMsg;
import tech.nodeforia.server.gen.edge.v1.EdgeVersion;
import tech.nodeforia.server.gen.edge.v1.RuleChainMetadataUpdateMsg;
import tech.nodeforia.server.gen.edge.v1.UpdateMsgType;
import tech.nodeforia.server.queue.util.TbCoreComponent;
import tech.nodeforia.server.service.edge.EdgeMsgConstructorUtils;
import tech.nodeforia.server.service.edge.rpc.processor.BaseEdgeProcessor;

@Slf4j
@Component
@TbCoreComponent
public class RuleChainMetadataEdgeProcessor extends BaseEdgeProcessor {

    @Override
    public DownlinkMsg convertEdgeEventToDownlink(EdgeEvent edgeEvent, EdgeVersion edgeVersion) {
        RuleChainId ruleChainId = new RuleChainId(edgeEvent.getEntityId());
        RuleChain ruleChain = edgeCtx.getRuleChainService().findRuleChainById(edgeEvent.getTenantId(), ruleChainId);
        if (ruleChain != null) {
            RuleChainMetaData ruleChainMetaData = edgeCtx.getRuleChainService().loadRuleChainMetaData(edgeEvent.getTenantId(), ruleChainId);
            UpdateMsgType msgType = getUpdateMsgType(edgeEvent.getAction());
            RuleChainMetadataUpdateMsg ruleChainMetadataUpdateMsg = EdgeMsgConstructorUtils
                    .constructRuleChainMetadataUpdatedMsg(msgType, ruleChainMetaData, edgeVersion);
            return DownlinkMsg.newBuilder()
                    .setDownlinkMsgId(EdgeUtils.nextPositiveInt())
                    .addRuleChainMetadataUpdateMsg(ruleChainMetadataUpdateMsg)
                    .build();
        }
        return null;
    }

    @Override
    public EdgeEventType getEdgeEventType() {
        return EdgeEventType.RULE_CHAIN_METADATA;
    }

}
