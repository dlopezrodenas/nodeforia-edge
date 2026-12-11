// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.service.validator;

import org.springframework.stereotype.Component;
import tech.nodeforia.server.common.data.cloud.CloudEvent;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.dao.service.DataValidator;
import tech.nodeforia.server.exception.DataValidationException;

@Component
public class CloudEventDataValidator extends DataValidator<CloudEvent> {

    @Override
    protected void validateDataImpl(TenantId tenantId, CloudEvent cloudEvent) {
        if (cloudEvent.getAction() == null) {
            throw new DataValidationException("Edge Event action should be specified!");
        }
    }
}
