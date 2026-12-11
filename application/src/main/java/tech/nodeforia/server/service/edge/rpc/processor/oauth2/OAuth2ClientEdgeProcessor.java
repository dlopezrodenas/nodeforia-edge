// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.edge.rpc.processor.oauth2;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tech.nodeforia.server.common.data.EdgeUtils;
import tech.nodeforia.server.common.data.edge.EdgeEvent;
import tech.nodeforia.server.common.data.edge.EdgeEventType;
import tech.nodeforia.server.common.data.id.OAuth2ClientId;
import tech.nodeforia.server.common.data.oauth2.OAuth2Client;
import tech.nodeforia.server.gen.edge.v1.DownlinkMsg;
import tech.nodeforia.server.gen.edge.v1.EdgeVersion;
import tech.nodeforia.server.gen.edge.v1.OAuth2ClientUpdateMsg;
import tech.nodeforia.server.gen.edge.v1.UpdateMsgType;
import tech.nodeforia.server.queue.util.TbCoreComponent;
import tech.nodeforia.server.service.edge.EdgeMsgConstructorUtils;
import tech.nodeforia.server.service.edge.rpc.processor.BaseEdgeProcessor;

@Slf4j
@Component
@TbCoreComponent
public class OAuth2ClientEdgeProcessor extends BaseEdgeProcessor {

    @Override
    public DownlinkMsg convertEdgeEventToDownlink(EdgeEvent edgeEvent, EdgeVersion edgeVersion) {
        OAuth2ClientId oAuth2ClientId = new OAuth2ClientId(edgeEvent.getEntityId());

        switch (edgeEvent.getAction()) {
            case ADDED, UPDATED -> {
                boolean isPropagateToEdge = edgeCtx.getOAuth2ClientService().isPropagateOAuth2ClientToEdge(edgeEvent.getTenantId(), oAuth2ClientId);
                if (!isPropagateToEdge) {
                    return null;
                }
                OAuth2Client oAuth2Client = edgeCtx.getOAuth2ClientService().findOAuth2ClientById(edgeEvent.getTenantId(), oAuth2ClientId);
                if (oAuth2Client != null) {
                    UpdateMsgType msgType = getUpdateMsgType(edgeEvent.getAction());
                    OAuth2ClientUpdateMsg oAuth2ClientUpdateMsg = EdgeMsgConstructorUtils.constructOAuth2ClientUpdateMsg(msgType, oAuth2Client);
                    return DownlinkMsg.newBuilder()
                            .setDownlinkMsgId(EdgeUtils.nextPositiveInt())
                            .addOAuth2ClientUpdateMsg(oAuth2ClientUpdateMsg)
                            .build();
                }
            }
            case DELETED -> {
                OAuth2ClientUpdateMsg oAuth2ClientDeleteMsg = EdgeMsgConstructorUtils.constructOAuth2ClientDeleteMsg(oAuth2ClientId);
                return DownlinkMsg.newBuilder()
                        .setDownlinkMsgId(EdgeUtils.nextPositiveInt())
                        .addOAuth2ClientUpdateMsg(oAuth2ClientDeleteMsg)
                        .build();
            }
        }
        return null;
    }

    @Override
    public EdgeEventType getEdgeEventType() {
        return EdgeEventType.OAUTH2_CLIENT;
    }

}
