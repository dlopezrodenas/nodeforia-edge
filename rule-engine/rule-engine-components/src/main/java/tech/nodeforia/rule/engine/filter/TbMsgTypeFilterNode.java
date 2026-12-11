// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.rule.engine.filter;

import tech.nodeforia.rule.engine.api.RuleNode;
import tech.nodeforia.rule.engine.api.TbContext;
import tech.nodeforia.rule.engine.api.TbNode;
import tech.nodeforia.rule.engine.api.TbNodeConfiguration;
import tech.nodeforia.rule.engine.api.TbNodeException;
import tech.nodeforia.rule.engine.api.util.TbNodeUtils;
import tech.nodeforia.server.common.data.msg.TbNodeConnectionType;
import tech.nodeforia.server.common.data.plugin.ComponentType;
import tech.nodeforia.server.common.msg.TbMsg;

@RuleNode(
        type = ComponentType.FILTER,
        name = "message type filter",
        configClazz = TbMsgTypeFilterNodeConfiguration.class,
        relationTypes = {TbNodeConnectionType.TRUE, TbNodeConnectionType.FALSE},
        nodeDescription = "Filter incoming messages by Message Type",
        nodeDetails = "If incoming message type is expected - send Message via <b>True</b> chain, otherwise <b>False</b> chain is used.<br><br>" +
                "Output connections: <code>True</code>, <code>False</code>, <code>Failure</code>",
        configDirective = "tbFilterNodeMessageTypeConfig",
        docUrl = "https://thingsboard.io/docs/user-guide/rule-engine-2-0/nodes/filter/message-type-filter/"
)
public class TbMsgTypeFilterNode implements TbNode {

    private TbMsgTypeFilterNodeConfiguration config;

    @Override
    public void init(TbContext ctx, TbNodeConfiguration configuration) throws TbNodeException {
        config = TbNodeUtils.convert(configuration, TbMsgTypeFilterNodeConfiguration.class);
    }

    @Override
    public void onMsg(TbContext ctx, TbMsg msg) {
        ctx.tellNext(msg, config.getMessageTypes().contains(msg.getType()) ? TbNodeConnectionType.TRUE : TbNodeConnectionType.FALSE);
    }

}
