// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.edge.rpc.fetch;

import lombok.extern.slf4j.Slf4j;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.page.PageLink;
import tech.nodeforia.server.common.data.widget.DeprecatedFilter;
import tech.nodeforia.server.common.data.widget.WidgetTypeFilter;
import tech.nodeforia.server.common.data.widget.WidgetTypeInfo;
import tech.nodeforia.server.dao.widget.WidgetTypeService;

@Slf4j
public class TenantWidgetTypesEdgeEventFetcher extends BaseWidgetTypesEdgeEventFetcher {

    public TenantWidgetTypesEdgeEventFetcher(WidgetTypeService widgetTypeService) {
        super(widgetTypeService);
    }
    @Override
    protected PageData<WidgetTypeInfo> findWidgetTypes(TenantId tenantId, PageLink pageLink) {
        return widgetTypeService.findTenantWidgetTypesByTenantIdAndPageLink(
                WidgetTypeFilter.builder()
                        .tenantId(tenantId)
                        .fullSearch(false)
                        .deprecatedFilter(DeprecatedFilter.ALL)
                        .widgetTypes(null).build(),
                pageLink);
    }
}
