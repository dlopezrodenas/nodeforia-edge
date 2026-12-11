// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.entitiy.domain;

import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.common.data.domain.Domain;
import tech.nodeforia.server.common.data.id.OAuth2ClientId;

import java.util.List;

public interface TbDomainService {

    Domain save(Domain domain, List<OAuth2ClientId> oAuth2Clients, User user) throws Exception;

    void updateOauth2Clients(Domain domain, List<OAuth2ClientId> oAuth2ClientIds, User user);

    void delete(Domain domain, User user);

}
