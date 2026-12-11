// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.security.model.token;

import tech.nodeforia.server.common.data.security.model.JwtToken;

import java.io.Serializable;

public record RawAccessJwtToken(String token) implements JwtToken, Serializable {

}
