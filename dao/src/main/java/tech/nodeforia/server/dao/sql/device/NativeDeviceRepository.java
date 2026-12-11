// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.sql.device;

import org.springframework.data.domain.Pageable;
import tech.nodeforia.server.common.data.DeviceIdInfo;
import tech.nodeforia.server.common.data.ProfileEntityIdInfo;
import tech.nodeforia.server.common.data.page.PageData;

public interface NativeDeviceRepository extends NativeProfileEntityRepository {

    PageData<DeviceIdInfo> findDeviceIdInfos(Pageable pageable);

}
