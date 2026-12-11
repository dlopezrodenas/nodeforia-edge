// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.edge.rpc.fetch;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tech.nodeforia.server.common.data.EdgeUtils;
import tech.nodeforia.server.common.data.domain.DomainInfo;
import tech.nodeforia.server.common.data.edge.Edge;
import tech.nodeforia.server.common.data.edge.EdgeEvent;
import tech.nodeforia.server.common.data.edge.EdgeEventActionType;
import tech.nodeforia.server.common.data.edge.EdgeEventType;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.page.PageLink;
import tech.nodeforia.server.dao.domain.DomainService;

@AllArgsConstructor
@Slf4j
public class OAuth2EdgeEventFetcher extends BasePageableEdgeEventFetcher<DomainInfo> {

    private final DomainService domainService;

    @Override
    PageData<DomainInfo> fetchEntities(TenantId tenantId, Edge edge, PageLink pageLink) {
        return domainService.findDomainInfosByTenantId(TenantId.SYS_TENANT_ID, pageLink);
    }

    @Override
    EdgeEvent constructEdgeEvent(TenantId tenantId, Edge edge, DomainInfo domainInfo) {
        return EdgeUtils.constructEdgeEvent(tenantId, edge.getId(), EdgeEventType.DOMAIN,
                EdgeEventActionType.ADDED, domainInfo.getId(), null);
    }

}
