// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.sql.device;

import org.springframework.data.domain.Pageable;
import tech.nodeforia.server.common.data.ProfileEntityIdInfo;
import tech.nodeforia.server.common.data.page.PageData;

import java.util.UUID;

public interface NativeProfileEntityRepository {

    PageData<ProfileEntityIdInfo> findProfileEntityIdInfos(Pageable pageable);

    PageData<ProfileEntityIdInfo> findProfileEntityIdInfosByTenantId(UUID tenantId, Pageable pageable);

}
