// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.sync.ie.importing.impl;

import lombok.Getter;
import tech.nodeforia.server.common.data.id.EntityId;

public class MissingEntityException extends ImportServiceException {

    private static final long serialVersionUID = 3669135386955906022L;
    @Getter
    private final EntityId entityId;

    public MissingEntityException(EntityId entityId) {
        this.entityId = entityId;
    }
}
