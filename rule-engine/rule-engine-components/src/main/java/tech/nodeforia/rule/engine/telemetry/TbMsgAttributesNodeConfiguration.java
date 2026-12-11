// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.rule.engine.telemetry;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import tech.nodeforia.rule.engine.api.NodeConfiguration;
import tech.nodeforia.rule.engine.telemetry.settings.AttributesProcessingSettings;
import tech.nodeforia.server.common.data.DataConstants;

import static tech.nodeforia.rule.engine.telemetry.settings.AttributesProcessingSettings.OnEveryMessage;

@Data
public class TbMsgAttributesNodeConfiguration implements NodeConfiguration<TbMsgAttributesNodeConfiguration> {

    @NotNull
    private AttributesProcessingSettings processingSettings;

    private String scope;

    private boolean notifyDevice;
    private boolean sendAttributesUpdatedNotification;
    private boolean updateAttributesOnlyOnValueChange;

    @Override
    public TbMsgAttributesNodeConfiguration defaultConfiguration() {
        TbMsgAttributesNodeConfiguration configuration = new TbMsgAttributesNodeConfiguration();
        configuration.setProcessingSettings(new OnEveryMessage());
        configuration.setScope(DataConstants.SERVER_SCOPE);
        configuration.setNotifyDevice(false);
        configuration.setSendAttributesUpdatedNotification(false);
        // Since version 1. For an existing rule nodes for version 0. See the TbNode implementation
        configuration.setUpdateAttributesOnlyOnValueChange(true);
        return configuration;
    }

}
