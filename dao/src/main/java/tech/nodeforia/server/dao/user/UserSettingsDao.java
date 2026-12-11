// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.user;

import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.id.UserId;
import tech.nodeforia.server.common.data.settings.UserSettings;
import tech.nodeforia.server.common.data.settings.UserSettingsCompositeKey;
import tech.nodeforia.server.common.data.settings.UserSettingsType;

import java.util.List;

public interface UserSettingsDao {

    UserSettings save(TenantId tenantId, UserSettings userSettings);

    UserSettings findById(TenantId tenantId, UserSettingsCompositeKey key);

    void removeById(TenantId tenantId, UserSettingsCompositeKey key);

    void removeByUserId(TenantId tenantId, UserId userId);

    List<UserSettings> findByTypeAndPath(TenantId tenantId, UserSettingsType type, String... path);

}
