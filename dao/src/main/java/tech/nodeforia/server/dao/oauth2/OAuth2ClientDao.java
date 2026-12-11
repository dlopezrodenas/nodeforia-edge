// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.oauth2;

import tech.nodeforia.server.common.data.id.OAuth2ClientId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.oauth2.OAuth2Client;
import tech.nodeforia.server.common.data.oauth2.PlatformType;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.page.PageLink;
import tech.nodeforia.server.dao.Dao;

import java.util.List;
import java.util.UUID;

public interface OAuth2ClientDao extends Dao<OAuth2Client> {

    PageData<OAuth2Client> findByTenantId(UUID tenantId, PageLink pageLink);

    List<OAuth2Client> findEnabledByDomainName(String domainName);

    List<OAuth2Client> findEnabledByPkgNameAndPlatformType(String pkgName, PlatformType platformType);

    List<OAuth2Client> findByDomainId(UUID domainId);

    List<OAuth2Client> findByMobileAppBundleId(UUID mobileAppBundleId);

    String findAppSecret(UUID id, String pkgName, PlatformType platformType);

    void deleteByTenantId(UUID tenantId);

    List<OAuth2Client> findByIds(UUID tenantId, List<OAuth2ClientId> oAuth2ClientIds);

    boolean isPropagateToEdge(TenantId tenantId, UUID oAuth2ClientId);

}
