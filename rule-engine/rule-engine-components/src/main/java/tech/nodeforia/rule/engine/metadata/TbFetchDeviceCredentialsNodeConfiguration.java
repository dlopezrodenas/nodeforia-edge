// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.rule.engine.metadata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.EqualsAndHashCode;
import tech.nodeforia.rule.engine.api.NodeConfiguration;
import tech.nodeforia.rule.engine.util.TbMsgSource;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class TbFetchDeviceCredentialsNodeConfiguration extends TbAbstractFetchToNodeConfiguration implements NodeConfiguration<TbFetchDeviceCredentialsNodeConfiguration> {

    @Override
    public TbFetchDeviceCredentialsNodeConfiguration defaultConfiguration() {
        var configuration = new TbFetchDeviceCredentialsNodeConfiguration();
        configuration.setFetchTo(TbMsgSource.METADATA);
        return configuration;
    }

}
