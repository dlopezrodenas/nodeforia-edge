// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.service.validator;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tech.nodeforia.common.util.SsrfProtectionValidator;
import tech.nodeforia.server.common.data.ai.AiModel;
import tech.nodeforia.server.common.data.ai.provider.AiProviderConfig;
import tech.nodeforia.server.common.data.ai.provider.AzureOpenAiProviderConfig;
import tech.nodeforia.server.common.data.ai.provider.OllamaProviderConfig;
import tech.nodeforia.server.common.data.ai.provider.OpenAiProviderConfig;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.dao.ai.AiModelDao;
import tech.nodeforia.server.exception.DataValidationException;
import tech.nodeforia.server.dao.service.DataValidator;
import tech.nodeforia.server.dao.tenant.TenantService;

import java.net.URI;
import java.util.Optional;

@Component
@RequiredArgsConstructor
class AiModelDataValidator extends DataValidator<AiModel> {

    private final TenantService tenantService;
    private final AiModelDao aiModelDao;

    @Override
    protected AiModel validateUpdate(TenantId tenantId, AiModel model) {
        Optional<AiModel> existing = aiModelDao.findByTenantIdAndId(tenantId, model.getId());
        if (existing.isEmpty()) {
            throw new DataValidationException("Cannot update non-existent AI model!");
        }
        return existing.get();
    }

    @Override
    protected void validateDataImpl(TenantId tenantId, AiModel model) {
        // ID validation
        if (model.getId() != null) {
            if (model.getUuidId() == null) {
                throw new DataValidationException("AI model UUID should be specified!");
            }
            if (model.getId().isNullUid()) {
                throw new DataValidationException("AI model UUID must not be the reserved null value!");
            }
        }

        // tenant ID validation
        if (model.getTenantId() == null || model.getTenantId().getId() == null) {
            throw new DataValidationException("AI model should be assigned to tenant!");
        }
        if (model.getTenantId().isSysTenantId()) {
            throw new DataValidationException("AI model cannot be assigned to the system tenant!");
        }
        if (!tenantService.tenantExists(tenantId)) {
            throw new DataValidationException("AI model reference a non-existent tenant!");
        }

        // provider URL SSRF validation
        if (model.getConfiguration() != null) {
            AiProviderConfig providerConfig = model.getConfiguration().providerConfig();
            String url = null;
            if (providerConfig instanceof OpenAiProviderConfig c) {
                url = c.baseUrl();
            } else if (providerConfig instanceof AzureOpenAiProviderConfig c) {
                url = c.endpoint();
            } else if (providerConfig instanceof OllamaProviderConfig c) {
                url = c.baseUrl();
            }
            if (url != null) {
                try {
                    SsrfProtectionValidator.validateUri(URI.create(url));
                } catch (Exception e) {
                    throw new DataValidationException("AI model provider URL is not allowed: " + e.getMessage());
                }
            }
        }
    }

}
