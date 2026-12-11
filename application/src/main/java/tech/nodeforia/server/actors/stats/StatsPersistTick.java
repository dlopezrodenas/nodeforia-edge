// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.actors.stats;

import tech.nodeforia.server.common.msg.MsgType;
import tech.nodeforia.server.common.msg.TbActorMsg;

public enum StatsPersistTick implements TbActorMsg {
    INSTANCE;

    @Override
    public MsgType getMsgType() {
        return MsgType.STATS_PERSIST_TICK_MSG;
    }
}
