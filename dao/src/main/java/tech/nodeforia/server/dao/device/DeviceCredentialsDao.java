// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.device;

import tech.nodeforia.server.common.data.id.DeviceId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.security.DeviceCredentials;
import tech.nodeforia.server.dao.Dao;

import java.util.UUID;

/**
 * The Interface DeviceCredentialsDao.
 */
public interface DeviceCredentialsDao extends Dao<DeviceCredentials> {

    /**
     * Save or update device credentials object
     *
     * @param tenantId the device tenant id
     * @param deviceCredentials the device credentials object
     * @return saved device credentials object
     */
    DeviceCredentials save(TenantId tenantId, DeviceCredentials deviceCredentials);

    DeviceCredentials saveAndFlush(TenantId tenantId, DeviceCredentials deviceCredentials);

    /**
     * Find device credentials by device id.
     *
     * @param deviceId the device id
     * @return the device credentials object
     */
    DeviceCredentials findByDeviceId(TenantId tenantId, UUID deviceId);

    /**
     * Find device credentials by credentials id.
     *
     * @param credentialsId the credentials id
     * @return the device credentials object
     */
    DeviceCredentials findByCredentialsId(TenantId tenantId, String credentialsId);

    DeviceCredentials removeByDeviceId(TenantId tenantId, DeviceId deviceId);

}
