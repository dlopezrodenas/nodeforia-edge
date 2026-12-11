// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.ota;

import tech.nodeforia.server.common.data.OtaPackage;
import tech.nodeforia.server.common.data.id.OtaPackageId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.dao.Dao;
import tech.nodeforia.server.dao.ExportableEntityDao;
import tech.nodeforia.server.dao.TenantEntityWithDataDao;

import java.util.UUID;

public interface OtaPackageDao extends Dao<OtaPackage>, TenantEntityWithDataDao, ExportableEntityDao<OtaPackageId, OtaPackage> {

    Long sumDataSizeByTenantId(TenantId tenantId);

    OtaPackage findOtaPackageByTenantIdAndTitleAndVersion(TenantId tenantId, String title, String version);

    Long getDataOidById(UUID id);

    Integer unlinkLargeObject(Long dataOid);

}
