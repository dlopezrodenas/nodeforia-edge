// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.solutions.data;

import lombok.Data;
import lombok.EqualsAndHashCode;
import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.rule.RuleChainType;

import java.util.UUID;

@Data
@EqualsAndHashCode(callSuper = true)
public class CreatedRuleChainInfo extends CreatedEntityInfo {

    private RuleChainType ruleChainType;

    public CreatedRuleChainInfo(String name, RuleChainType ruleChainType, String owner) {
        super(name, EntityType.RULE_CHAIN, owner);
        this.ruleChainType = ruleChainType;
    }

    @Override
    public String getEntityPageLink(UUID id) {
        return ruleChainType == RuleChainType.EDGE ? "/edgeManagement/ruleChains/" + id : "/ruleChains/" + id;
    }
}
