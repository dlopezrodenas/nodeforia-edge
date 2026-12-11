// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.edge.rpc.processor.rule;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.util.Pair;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.server.common.data.id.RuleChainId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.rule.RuleChain;
import tech.nodeforia.server.common.data.rule.RuleChainMetaData;
import tech.nodeforia.server.common.data.rule.RuleChainType;
import tech.nodeforia.server.common.data.rule.RuleNode;
import tech.nodeforia.server.dao.service.DataValidator;
import tech.nodeforia.server.exception.DataValidationException;
import tech.nodeforia.server.gen.edge.v1.RuleChainMetadataUpdateMsg;
import tech.nodeforia.server.gen.edge.v1.RuleChainUpdateMsg;
import tech.nodeforia.server.service.edge.rpc.processor.BaseEdgeProcessor;

import java.util.function.Function;

@Slf4j
public class BaseRuleChainProcessor extends BaseEdgeProcessor {

    @Autowired
    private DataValidator<RuleChain> ruleChainValidator;

    protected Pair<Boolean, Boolean> saveOrUpdateRuleChain(TenantId tenantId, RuleChainId ruleChainId, RuleChainUpdateMsg ruleChainUpdateMsg, RuleChainType ruleChainType) {
        boolean created = false;
        RuleChain ruleChainFromDb = findTenantEntity(tenantId, ruleChainId);
        if (ruleChainFromDb == null) {
            created = true;
        }

        RuleChain ruleChain = JacksonUtil.fromString(ruleChainUpdateMsg.getEntity(), RuleChain.class, true);
        if (ruleChain == null) {
            throw new RuntimeException("[{" + tenantId + "}] ruleChainUpdateMsg {" + ruleChainUpdateMsg + "} cannot be converted to rule chain");
        }
        ruleChain.setTenantId(tenantId);
        ruleChain.setId(created ? null : ruleChainId);
        boolean isRoot = ruleChain.isRoot();
        if (RuleChainType.CORE.equals(ruleChainType)) {
            ruleChain.setRoot(false);
        } else {
            ruleChain.setRoot(ruleChainFromDb == null ? false : ruleChainFromDb.isRoot());
        }
        ruleChain.setType(ruleChainType);

        ruleChainValidator.validate(ruleChain, RuleChain::getTenantId);
        if (created) {
            ruleChain.setId(ruleChainId);
        }
        edgeCtx.getRuleChainService().saveRuleChain(ruleChain, true, false);
        return Pair.of(created, isRoot);
    }

    protected void saveOrUpdateRuleChainMetadata(TenantId tenantId, RuleChainMetadataUpdateMsg ruleChainMetadataUpdateMsg) {
        RuleChainMetaData ruleChainMetadata = JacksonUtil.fromString(ruleChainMetadataUpdateMsg.getEntity(), RuleChainMetaData.class, true);
        if (ruleChainMetadata == null) {
            throw new RuntimeException("[{" + tenantId + "}] ruleChainMetadataUpdateMsg {" + ruleChainMetadataUpdateMsg + "} cannot be converted to rule chain metadata");
        }
        if (ruleChainMetadata.getRuleChainId() == null || !isTenantEntity(tenantId, ruleChainMetadata.getRuleChainId())) {
            throw new DataValidationException("Rule chain metadata is referencing to non-existent rule chain!");
        }
        if (!ruleChainMetadata.getNodes().isEmpty()) {
            ruleChainMetadata.setVersion(null);
            for (RuleNode ruleNode : ruleChainMetadata.getNodes()) {
                ruleNode.setRuleChainId(null);
                ruleNode.setId(null);
            }
            edgeCtx.getRuleChainService().saveRuleChainMetaData(tenantId, ruleChainMetadata, Function.identity(), true);
        }
    }
}
