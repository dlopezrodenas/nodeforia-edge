// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.mobile;

import tech.nodeforia.server.common.data.id.MobileAppBundleId;
import tech.nodeforia.server.common.data.id.OAuth2ClientId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.mobile.bundle.MobileAppBundle;
import tech.nodeforia.server.common.data.mobile.bundle.MobileAppBundleInfo;
import tech.nodeforia.server.common.data.oauth2.PlatformType;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.page.PageLink;
import tech.nodeforia.server.dao.entity.EntityDaoService;

import java.util.List;

public interface MobileAppBundleService extends EntityDaoService {

    MobileAppBundle saveMobileAppBundle(TenantId tenantId, MobileAppBundle mobileAppBundle);

    void updateOauth2Clients(TenantId tenantId, MobileAppBundleId mobileAppBundleId, List<OAuth2ClientId> oAuth2ClientIds);

    MobileAppBundle findMobileAppBundleById(TenantId tenantId, MobileAppBundleId mobileAppBundleId);

    PageData<MobileAppBundleInfo> findMobileAppBundleInfosByTenantId(TenantId tenantId, PageLink pageLink);

    MobileAppBundleInfo findMobileAppBundleInfoById(TenantId tenantId, MobileAppBundleId mobileAppBundleId);

    MobileAppBundle findMobileAppBundleByPkgNameAndPlatform(TenantId tenantId, String pkgName, PlatformType platform);

    void deleteMobileAppBundleById(TenantId tenantId, MobileAppBundleId mobileAppBundleId);

}
