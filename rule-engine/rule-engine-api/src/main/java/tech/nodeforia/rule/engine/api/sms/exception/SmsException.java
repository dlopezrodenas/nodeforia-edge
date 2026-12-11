// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.rule.engine.api.sms.exception;

public abstract class SmsException extends RuntimeException {

    public SmsException(String msg) {
        super(msg);
    }

    public SmsException(String msg, Throwable cause) {
        super(msg, cause);
    }

}
