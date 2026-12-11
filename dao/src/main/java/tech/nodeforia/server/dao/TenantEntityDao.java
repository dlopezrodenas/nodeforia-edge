// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao;

import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.page.PageLink;

public interface TenantEntityDao<T> {

    default Long countByTenantId(TenantId tenantId) {
        throw new UnsupportedOperationException();
    }

    default PageData<T> findAllByTenantId(TenantId tenantId, PageLink pageLink) {
        throw new UnsupportedOperationException();
    }

}
