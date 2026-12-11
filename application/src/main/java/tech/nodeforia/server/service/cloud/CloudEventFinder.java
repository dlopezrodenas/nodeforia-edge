// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.cloud;

import tech.nodeforia.server.common.data.cloud.CloudEvent;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.page.TimePageLink;

@FunctionalInterface
public interface CloudEventFinder {

    PageData<CloudEvent> find(TenantId tenantId, Long seqIdStart, Long seqIdEnd, TimePageLink pageLink);
}