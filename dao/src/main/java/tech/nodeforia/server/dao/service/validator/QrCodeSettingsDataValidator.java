// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.service.validator;

import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tech.nodeforia.server.common.data.id.MobileAppBundleId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.mobile.app.MobileApp;
import tech.nodeforia.server.common.data.mobile.app.MobileAppStatus;
import tech.nodeforia.server.common.data.mobile.qrCodeSettings.QrCodeSettings;
import tech.nodeforia.server.common.data.oauth2.PlatformType;
import tech.nodeforia.server.exception.DataValidationException;
import tech.nodeforia.server.dao.mobile.MobileAppDao;
import tech.nodeforia.server.dao.service.DataValidator;

@Component
@AllArgsConstructor
public class QrCodeSettingsDataValidator extends DataValidator<QrCodeSettings> {

    @Autowired
    MobileAppDao mobileAppDao;

    @Override
    protected void validateDataImpl(TenantId tenantId, QrCodeSettings qrCodeSettings) {
        MobileAppBundleId mobileAppBundleId = qrCodeSettings.getMobileAppBundleId();
        if (!qrCodeSettings.isUseDefaultApp() && (mobileAppBundleId == null)) {
            throw new DataValidationException("Mobile app bundle is required to use custom application!");
        }
        if (!qrCodeSettings.isUseDefaultApp()) {
            if (qrCodeSettings.isAndroidEnabled()) {
                MobileApp androidApp = mobileAppDao.findByBundleIdAndPlatformType(tenantId, mobileAppBundleId, PlatformType.ANDROID);
                if (androidApp != null && androidApp.getStatus() != MobileAppStatus.PUBLISHED) {
                    throw new DataValidationException("The mobile app bundle references an Android app that has not been published!");
                }
            }
            if (qrCodeSettings.isIosEnabled()) {
                MobileApp iosApp = mobileAppDao.findByBundleIdAndPlatformType(tenantId, mobileAppBundleId, PlatformType.IOS);
                if (iosApp != null && iosApp.getStatus() != MobileAppStatus.PUBLISHED) {
                    throw new DataValidationException("The mobile app bundle references an iOS app that has not been published!");
                }
            }
        }
    }
}
