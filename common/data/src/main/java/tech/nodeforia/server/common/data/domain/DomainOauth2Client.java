// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import tech.nodeforia.server.common.data.id.DomainId;
import tech.nodeforia.server.common.data.id.OAuth2ClientId;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class DomainOauth2Client {

    private DomainId domainId;
    private OAuth2ClientId oAuth2ClientId;

}
