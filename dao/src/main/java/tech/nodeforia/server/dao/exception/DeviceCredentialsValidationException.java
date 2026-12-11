// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.exception;

import tech.nodeforia.server.exception.DataValidationException;

public class DeviceCredentialsValidationException extends DataValidationException {

    public DeviceCredentialsValidationException(String message) {
        super(message);
    }

}
