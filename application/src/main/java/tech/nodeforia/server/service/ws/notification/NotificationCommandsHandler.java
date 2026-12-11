// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.ws.notification;

import tech.nodeforia.server.service.ws.WebSocketSessionRef;
import tech.nodeforia.server.service.ws.notification.cmd.MarkAllNotificationsAsReadCmd;
import tech.nodeforia.server.service.ws.notification.cmd.MarkNotificationsAsReadCmd;
import tech.nodeforia.server.service.ws.notification.cmd.NotificationsCountSubCmd;
import tech.nodeforia.server.service.ws.notification.cmd.NotificationsSubCmd;
import tech.nodeforia.server.service.ws.telemetry.cmd.v2.UnsubscribeCmd;

public interface NotificationCommandsHandler {

    void handleUnreadNotificationsSubCmd(WebSocketSessionRef sessionRef, NotificationsSubCmd cmd);

    void handleUnreadNotificationsCountSubCmd(WebSocketSessionRef sessionRef, NotificationsCountSubCmd cmd);

    void handleMarkAsReadCmd(WebSocketSessionRef sessionRef, MarkNotificationsAsReadCmd cmd);

    void handleMarkAllAsReadCmd(WebSocketSessionRef sessionRef, MarkAllNotificationsAsReadCmd cmd);

    void handleUnsubCmd(WebSocketSessionRef sessionRef, UnsubscribeCmd cmd);

}
