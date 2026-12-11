// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.rule;

import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.page.PageLink;
import tech.nodeforia.server.common.data.rule.RuleNodeState;
import tech.nodeforia.server.dao.Dao;

import java.util.UUID;

/**
 * Created by igor on 3/12/18.
 */
public interface RuleNodeStateDao extends Dao<RuleNodeState> {

    PageData<RuleNodeState> findByRuleNodeId(UUID ruleNodeId, PageLink pageLink);

    RuleNodeState findByRuleNodeIdAndEntityId(UUID ruleNodeId, UUID entityId);

    void removeByRuleNodeId(UUID ruleNodeId);

    void removeByRuleNodeIdAndEntityId(UUID ruleNodeId, UUID entityId);
}
