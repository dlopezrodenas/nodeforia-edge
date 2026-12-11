// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.rule;

import lombok.Data;
import lombok.EqualsAndHashCode;
import tech.nodeforia.server.common.data.BaseData;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.id.RuleNodeId;
import tech.nodeforia.server.common.data.id.RuleNodeStateId;

@Data
@EqualsAndHashCode(callSuper = true)
public class RuleNodeState extends BaseData<RuleNodeStateId> {

    private RuleNodeId ruleNodeId;
    private EntityId entityId;
    private String stateData;

    public RuleNodeState() {
        super();
    }

    public RuleNodeState(RuleNodeStateId id) {
        super(id);
    }

    public RuleNodeState(RuleNodeState event) {
        super(event);
    }
}
