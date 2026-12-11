// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.entitiy.tenant;

import tech.nodeforia.server.common.data.Tenant;

public interface TbTenantService {

    Tenant save(Tenant tenant) throws Exception;

    void delete(Tenant tenant) throws Exception;

}
