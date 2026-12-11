// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.subscription;

import tech.nodeforia.server.service.ws.WebSocketSessionRef;
import tech.nodeforia.server.service.ws.telemetry.cmd.v2.AlarmCountCmd;
import tech.nodeforia.server.service.ws.telemetry.cmd.v2.AlarmDataCmd;
import tech.nodeforia.server.service.ws.telemetry.cmd.v2.AlarmStatusCmd;
import tech.nodeforia.server.service.ws.telemetry.cmd.v2.EntityCountCmd;
import tech.nodeforia.server.service.ws.telemetry.cmd.v2.EntityDataCmd;
import tech.nodeforia.server.service.ws.telemetry.cmd.v2.UnsubscribeCmd;

public interface TbEntityDataSubscriptionService {

    void handleCmd(WebSocketSessionRef sessionId, EntityDataCmd cmd);

    void handleCmd(WebSocketSessionRef sessionId, EntityCountCmd cmd);

    void handleCmd(WebSocketSessionRef sessionId, AlarmDataCmd cmd);

    void handleCmd(WebSocketSessionRef sessionId, AlarmCountCmd cmd);

    void handleCmd(WebSocketSessionRef session, AlarmStatusCmd cmd);

    void cancelSubscription(String sessionId, UnsubscribeCmd subscriptionId);

    void cancelAllSessionSubscriptions(String sessionId);

}
