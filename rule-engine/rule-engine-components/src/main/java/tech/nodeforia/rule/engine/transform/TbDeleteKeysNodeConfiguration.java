// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.rule.engine.transform;

import lombok.Data;
import tech.nodeforia.rule.engine.api.NodeConfiguration;
import tech.nodeforia.rule.engine.util.TbMsgSource;

import java.util.Collections;
import java.util.Set;

@Data
public class TbDeleteKeysNodeConfiguration implements NodeConfiguration<TbDeleteKeysNodeConfiguration> {

    private TbMsgSource deleteFrom;
    private Set<String> keys;

    @Override
    public TbDeleteKeysNodeConfiguration defaultConfiguration() {
        TbDeleteKeysNodeConfiguration configuration = new TbDeleteKeysNodeConfiguration();
        configuration.setKeys(Collections.emptySet());
        configuration.setDeleteFrom(TbMsgSource.DATA);
        return configuration;
    }

}
