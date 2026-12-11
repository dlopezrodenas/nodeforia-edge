// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.resource;

import tech.nodeforia.server.common.data.Dashboard;
import tech.nodeforia.server.common.data.ResourceExportData;
import tech.nodeforia.server.common.data.TbResource;
import tech.nodeforia.server.common.data.TbResourceDeleteResult;
import tech.nodeforia.server.common.data.TbResourceInfo;
import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.common.data.exception.ThingsboardException;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.lwm2m.LwM2mObject;
import tech.nodeforia.server.common.data.page.PageLink;
import tech.nodeforia.server.common.data.widget.WidgetTypeDetails;
import tech.nodeforia.server.service.security.model.SecurityUser;

import java.util.List;

public interface TbResourceService {

    default TbResourceInfo save(TbResource entity) throws Exception {
        return save(entity, null);
    }

    TbResourceInfo save(TbResource entity, SecurityUser user) throws Exception;

    TbResourceDeleteResult delete(TbResourceInfo entity, boolean force, User user);

    List<LwM2mObject> findLwM2mObject(TenantId tenantId,
                                      String sortOrder,
                                      String sortProperty,
                                      String[] objectIds);

    List<LwM2mObject> findLwM2mObjectPage(TenantId tenantId,
                                          String sortProperty,
                                          String sortOrder,
                                          PageLink pageLink);

    List<ResourceExportData> exportResources(Dashboard dashboard, SecurityUser user) throws ThingsboardException;

    List<ResourceExportData> exportResources(WidgetTypeDetails widgetTypeDetails, SecurityUser user) throws ThingsboardException;

    void importResources(List<ResourceExportData> resources, SecurityUser user) throws Exception;

}
