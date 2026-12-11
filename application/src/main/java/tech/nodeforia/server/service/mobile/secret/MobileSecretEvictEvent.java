// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.mobile.secret;

import lombok.Data;

@Data
public class MobileSecretEvictEvent {

    private final String secret;

}
