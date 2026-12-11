// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.settings;

import tech.nodeforia.server.common.data.AdminSettings;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.page.PageLink;
import tech.nodeforia.server.dao.Dao;

import java.util.UUID;

public interface AdminSettingsDao extends Dao<AdminSettings> {

    AdminSettings save(TenantId tenantId, AdminSettings adminSettings);

    AdminSettings findByTenantIdAndKey(UUID tenantId, String key);

    PageData<AdminSettings> findAllByTenantId(TenantId tenantId, PageLink pageLink);

    boolean removeByTenantIdAndKey(UUID tenantId, String key);

    void removeByTenantId(UUID tenantId);

}
