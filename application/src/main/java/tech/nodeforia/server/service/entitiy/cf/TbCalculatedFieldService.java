// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.entitiy.cf;

import com.fasterxml.jackson.databind.JsonNode;
import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.common.data.cf.CalculatedField;
import tech.nodeforia.server.common.data.cf.CalculatedFieldType;
import tech.nodeforia.server.common.data.exception.ThingsboardException;
import tech.nodeforia.server.common.data.id.CalculatedFieldId;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.page.PageLink;
import tech.nodeforia.server.service.security.model.SecurityUser;

public interface TbCalculatedFieldService {

    CalculatedField save(CalculatedField calculatedField, SecurityUser user) throws ThingsboardException;

    CalculatedField findById(CalculatedFieldId calculatedFieldId, SecurityUser user);

    PageData<CalculatedField> findByTenantIdAndEntityId(TenantId tenantId, EntityId entityId, CalculatedFieldType type, PageLink pageLink);

    void delete(CalculatedField calculatedField, User user);

    JsonNode executeTestScript(TenantId tenantId, JsonNode inputParams);

}
