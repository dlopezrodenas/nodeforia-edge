// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.util;

import tech.nodeforia.server.common.data.id.TenantId;

/**
 * Created by ashvayka on 24.10.18.
 */
public interface AsyncTask {

    TenantId getTenantId();

}
