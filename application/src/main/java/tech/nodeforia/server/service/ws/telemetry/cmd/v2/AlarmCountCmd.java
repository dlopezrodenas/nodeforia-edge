// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.ws.telemetry.cmd.v2;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import tech.nodeforia.server.common.data.query.AlarmCountQuery;
import tech.nodeforia.server.service.ws.WsCmdType;

public class AlarmCountCmd extends DataCmd {

    @Getter
    private final AlarmCountQuery query;

    @JsonCreator
    public AlarmCountCmd(@JsonProperty("cmdId") int cmdId,
                         @JsonProperty("query") AlarmCountQuery query) {
        super(cmdId);
        this.query = query;
    }

    @Override
    public WsCmdType getType() {
        return WsCmdType.ALARM_COUNT;
    }
}
