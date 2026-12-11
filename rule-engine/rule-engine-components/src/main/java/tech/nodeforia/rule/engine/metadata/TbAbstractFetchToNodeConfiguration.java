// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.rule.engine.metadata;

import lombok.Data;
import tech.nodeforia.rule.engine.util.TbMsgSource;

@Data
public abstract class TbAbstractFetchToNodeConfiguration {

    private TbMsgSource fetchTo;

}
