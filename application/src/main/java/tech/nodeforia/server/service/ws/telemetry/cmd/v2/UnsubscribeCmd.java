// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.ws.telemetry.cmd.v2;

import tech.nodeforia.server.service.ws.WsCmd;

public interface UnsubscribeCmd extends WsCmd {

    int getCmdId();

}
