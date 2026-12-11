// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.rule.engine.action;

import lombok.Data;
import tech.nodeforia.rule.engine.api.NodeConfiguration;
import tech.nodeforia.server.common.data.msg.TbMsgType;

@Data
public class TbDeviceStateNodeConfiguration implements NodeConfiguration<TbDeviceStateNodeConfiguration> {

    private TbMsgType event;

    @Override
    public TbDeviceStateNodeConfiguration defaultConfiguration() {
        var config = new TbDeviceStateNodeConfiguration();
        config.setEvent(TbMsgType.ACTIVITY_EVENT);
        return config;
    }

}
