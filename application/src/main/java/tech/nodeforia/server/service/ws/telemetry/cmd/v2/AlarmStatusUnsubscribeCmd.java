// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.ws.telemetry.cmd.v2;

import lombok.Data;
import tech.nodeforia.server.service.ws.WsCmdType;

@Data
public class AlarmStatusUnsubscribeCmd implements UnsubscribeCmd {

    private final int cmdId;

    @Override
    public WsCmdType getType() {
        return WsCmdType.ALARM_STATUS_UNSUBSCRIBE;
    }
}
