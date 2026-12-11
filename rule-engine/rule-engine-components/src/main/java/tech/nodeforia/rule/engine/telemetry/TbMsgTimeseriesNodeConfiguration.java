// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.rule.engine.telemetry;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import tech.nodeforia.rule.engine.api.NodeConfiguration;
import tech.nodeforia.rule.engine.telemetry.settings.TimeseriesProcessingSettings;

import static tech.nodeforia.rule.engine.telemetry.settings.TimeseriesProcessingSettings.OnEveryMessage;

@Data
public class TbMsgTimeseriesNodeConfiguration implements NodeConfiguration<TbMsgTimeseriesNodeConfiguration> {

    private long defaultTTL;
    private boolean useServerTs;
    @NotNull
    private TimeseriesProcessingSettings processingSettings;

    @Override
    public TbMsgTimeseriesNodeConfiguration defaultConfiguration() {
        TbMsgTimeseriesNodeConfiguration configuration = new TbMsgTimeseriesNodeConfiguration();
        configuration.setDefaultTTL(0L);
        configuration.setUseServerTs(false);
        configuration.setProcessingSettings(new OnEveryMessage());
        return configuration;
    }

}
