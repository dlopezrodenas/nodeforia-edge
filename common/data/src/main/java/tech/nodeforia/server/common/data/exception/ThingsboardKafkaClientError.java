// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.exception;

public class ThingsboardKafkaClientError extends Error {

    public ThingsboardKafkaClientError(String message) {
        super(message);
    }
}
