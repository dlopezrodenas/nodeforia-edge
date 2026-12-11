// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.exception;

import tech.nodeforia.server.common.data.EntityType;

public class EntityVersionMismatchException extends RuntimeException {

    public EntityVersionMismatchException(String message, Throwable cause) {
        super(message, cause);
    }

    public EntityVersionMismatchException(EntityType entityType, Throwable cause) {
        this((entityType != null ? entityType.getNormalName() : "Entity") + " was already changed by someone else", cause);
    }

}
