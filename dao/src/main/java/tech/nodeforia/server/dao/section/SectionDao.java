// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.section;

import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.SectionId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.page.PageLink;
import tech.nodeforia.server.common.data.section.Section;
import tech.nodeforia.server.dao.Dao;

import java.util.List;
import java.util.UUID;

public interface SectionDao extends Dao<Section> {

    PageData<Section> findByTenantIdAndCustomerId(TenantId tenantId, CustomerId customerId, PageLink pageLink);

    List<Section> findTreeByTenantIdAndCustomerId(TenantId tenantId, CustomerId customerId);

    List<Section> findTreeByTenantIdAndCustomerIdIncludingDeleted(TenantId tenantId, CustomerId customerId);

    Section findByIdIncludingDeleted(TenantId tenantId, UUID id);

    Section findByTenantIdAndCustomerIdAndNameAndParent(TenantId tenantId, CustomerId customerId, String name, SectionId parentSectionId);
}
