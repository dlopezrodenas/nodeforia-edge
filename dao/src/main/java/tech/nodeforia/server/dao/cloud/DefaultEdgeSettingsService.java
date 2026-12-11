// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.cloud;

import com.google.common.util.concurrent.ListenableFuture;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.server.common.data.AttributeScope;
import tech.nodeforia.server.common.data.DataConstants;
import tech.nodeforia.server.common.data.Tenant;
import tech.nodeforia.server.common.data.edge.EdgeSettings;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.kv.AttributeKvEntry;
import tech.nodeforia.server.common.data.kv.AttributesSaveResult;
import tech.nodeforia.server.common.data.kv.BaseAttributeKvEntry;
import tech.nodeforia.server.common.data.kv.StringDataEntry;
import tech.nodeforia.server.common.data.page.PageLink;
import tech.nodeforia.server.dao.attributes.AttributesService;
import tech.nodeforia.server.dao.tenant.TenantService;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class DefaultEdgeSettingsService implements EdgeSettingsService {

    private final AttributesService attributesService;
    private final TenantService tenantService;

    @Override
    public EdgeSettings findEdgeSettings() {
        try {
            List<Tenant> tenants = tenantService.findTenants(new PageLink(1)).getData();
            if (tenants.isEmpty()) {
                log.info("Tenant not found. Returning empty EdgeSettings!");
                return null;
            }
            TenantId tenantId = tenants.get(0).getId();
            Optional<AttributeKvEntry> attr =
                    attributesService.find(tenantId, tenantId, AttributeScope.SERVER_SCOPE, DataConstants.EDGE_SETTINGS_ATTR_KEY).get();

            if (attr.isPresent()) {
                log.trace("Found current edge settings {}", attr.get().getValueAsString());
                return JacksonUtil.fromString(attr.get().getValueAsString(), EdgeSettings.class);
            } else {
                log.trace("Edge settings not found");
                return null;
            }
        } catch (Exception e) {
            log.error("Fetching edge settings failed", e);
            throw new RuntimeException("Fetching edge settings failed", e);
        }
    }

    @Override
    public ListenableFuture<AttributesSaveResult> saveEdgeSettings(TenantId tenantId, EdgeSettings edgeSettings) {
        StringDataEntry dataEntry = new StringDataEntry(DataConstants.EDGE_SETTINGS_ATTR_KEY, JacksonUtil.toString(edgeSettings));
        BaseAttributeKvEntry edgeSettingAttr = new BaseAttributeKvEntry(dataEntry, System.currentTimeMillis());
        List<AttributeKvEntry> attributes = Collections.singletonList(edgeSettingAttr);

        return attributesService.save(tenantId, tenantId, AttributeScope.SERVER_SCOPE, attributes);
    }

}
