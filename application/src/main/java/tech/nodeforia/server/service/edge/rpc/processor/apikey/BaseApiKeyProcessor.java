// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.edge.rpc.processor.apikey;

import com.datastax.oss.driver.api.core.uuid.Uuids;
import lombok.extern.slf4j.Slf4j;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.server.common.data.edge.Edge;
import tech.nodeforia.server.common.data.id.ApiKeyId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.msg.TbMsgType;
import tech.nodeforia.server.common.data.pat.ApiKey;
import tech.nodeforia.server.exception.DataValidationException;
import tech.nodeforia.server.gen.edge.v1.ApiKeyUpdateMsg;
import tech.nodeforia.server.service.edge.rpc.processor.BaseEdgeProcessor;

@Slf4j
public abstract class BaseApiKeyProcessor extends BaseEdgeProcessor {

    protected boolean saveOrUpdateApiKey(TenantId tenantId, ApiKeyId apiKeyId, ApiKeyUpdateMsg apiKeyUpdateMsg) {
        boolean isCreated = false;
        try {
            ApiKey apiKey = JacksonUtil.fromString(apiKeyUpdateMsg.getEntity(), ApiKey.class, true);
            if (apiKey == null) {
                throw new RuntimeException("[{" + tenantId + "}] apiKeyUpdateMsg for apiKey {" + apiKeyId + "} cannot be converted to apiKey");
            }

            ApiKey existingApiKey = findTenantEntity(tenantId, apiKeyId);
            apiKey.setTenantId(tenantId);
            if (apiKey.getUserId() == null || !isTenantEntity(tenantId, apiKey.getUserId())) {
                throw new DataValidationException("API key is referencing to non-existent user!");
            }

            if (existingApiKey == null) {
                apiKey.setCreatedTime(Uuids.unixTimestamp(apiKeyId.getId()));
                isCreated = true;
            }

            apiKey.setId(apiKeyId);
            edgeCtx.getApiKeyService().saveApiKey(tenantId, apiKey, apiKey.getValue(), false);
        } catch (Exception e) {
            log.error("[{}] Failed to process apiKey update msg for apiKey [{}]", tenantId, apiKeyId, e);
            throw e;
        }
        return isCreated;
    }

    protected void deleteApiKey(TenantId tenantId, Edge edge, ApiKeyId apiKeyId) {
        ApiKey apiKey = edgeCtx.getApiKeyService().findApiKeyById(tenantId, apiKeyId);
        if (apiKey != null && tenantId.equals(apiKey.getTenantId())) {
            edgeCtx.getApiKeyService().deleteApiKey(tenantId, apiKey, false);
            pushEntityEventToRuleEngine(tenantId, edge, apiKey, TbMsgType.ENTITY_DELETED);
        }
    }

}
