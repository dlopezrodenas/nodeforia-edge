// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.edqs.query.processor;

import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.permission.QueryContext;
import tech.nodeforia.server.common.data.query.DeviceTypeFilter;
import tech.nodeforia.server.edqs.query.EdqsQuery;
import tech.nodeforia.server.edqs.repo.TenantRepo;

import java.util.List;

public class DeviceTypeQueryProcessor extends AbstractEntityProfileQueryProcessor<DeviceTypeFilter> {

    public DeviceTypeQueryProcessor(TenantRepo repo, QueryContext ctx, EdqsQuery query) {
        super(repo, ctx, query, (DeviceTypeFilter) query.getEntityFilter(), EntityType.DEVICE);
    }

    @Override
    protected String getEntityNameFilter(DeviceTypeFilter filter) {
        return filter.getDeviceNameFilter();
    }

    @Override
    protected List<String> getProfileNames(DeviceTypeFilter filter) {
        return filter.getDeviceTypes();
    }

    @Override
    protected EntityType getProfileEntityType() {
        return EntityType.DEVICE_PROFILE;
    }

}
