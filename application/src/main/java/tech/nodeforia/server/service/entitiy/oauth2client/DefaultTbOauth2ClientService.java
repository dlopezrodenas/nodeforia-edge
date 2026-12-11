// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.entitiy.oauth2client;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.common.data.audit.ActionType;
import tech.nodeforia.server.common.data.id.OAuth2ClientId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.oauth2.OAuth2Client;
import tech.nodeforia.server.dao.oauth2.OAuth2ClientService;
import tech.nodeforia.server.service.entitiy.AbstractTbEntityService;

@Service
@AllArgsConstructor
public class DefaultTbOauth2ClientService extends AbstractTbEntityService implements TbOauth2ClientService {

    private final OAuth2ClientService oAuth2ClientService;

    @Override
    public OAuth2Client save(OAuth2Client oAuth2Client, User user) throws Exception {
        ActionType actionType = oAuth2Client.getId() == null ? ActionType.ADDED : ActionType.UPDATED;
        TenantId tenantId = oAuth2Client.getTenantId();
        try {
            OAuth2Client savedClient = checkNotNull(oAuth2ClientService.saveOAuth2Client(tenantId, oAuth2Client));
            logEntityActionService.logEntityAction(tenantId, savedClient.getId(), savedClient, actionType, user);
            return savedClient;
        } catch (Exception e) {
            logEntityActionService.logEntityAction(tenantId, emptyId(EntityType.OAUTH2_CLIENT), oAuth2Client, actionType, user, e);
            throw e;
        }
    }

    @Override
    public void delete(OAuth2Client oAuth2Client, User user) {
        ActionType actionType = ActionType.DELETED;
        TenantId tenantId = oAuth2Client.getTenantId();
        OAuth2ClientId oAuth2ClientId = oAuth2Client.getId();
        try {
            oAuth2ClientService.deleteOAuth2ClientById(tenantId, oAuth2ClientId);
            logEntityActionService.logEntityAction(tenantId, oAuth2ClientId, oAuth2Client, actionType, user);
        } catch (Exception e) {
            logEntityActionService.logEntityAction(tenantId, oAuth2ClientId, oAuth2Client, actionType, user, e);
            throw e;
        }
    }
}
