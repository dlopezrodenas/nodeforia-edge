// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.service.validator;

import org.springframework.stereotype.Component;
import tech.nodeforia.server.common.data.domain.Domain;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.dao.exception.IncorrectParameterException;

@Component
public class DomainDataValidator extends AbstractHasOtaPackageValidator<Domain> {

    @Override
    protected void validateDataImpl(TenantId tenantId, Domain domain) {
        if (!isValidDomain(domain.getName())) {
            throw new IncorrectParameterException("Domain name " + domain.getName() + " is invalid");
        }
    }
}
