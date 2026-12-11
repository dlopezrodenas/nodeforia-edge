// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.mobile;

import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.mobile.qrCodeSettings.QrCodeSettings;
import tech.nodeforia.server.dao.Dao;


public interface QrCodeSettingsDao extends Dao<QrCodeSettings> {

    QrCodeSettings findByTenantId(TenantId tenantId);

    void removeByTenantId(TenantId tenantId);
}
