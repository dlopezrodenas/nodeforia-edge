// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.cloud;

import com.google.common.util.concurrent.ListenableFuture;
import tech.nodeforia.server.common.data.cloud.CloudEvent;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.page.TimePageLink;
import tech.nodeforia.server.dao.Dao;

import java.util.UUID;

public interface TsKvCloudEventDao extends Dao<CloudEvent> {

    ListenableFuture<Void> saveAsync(CloudEvent cloudEvent);

    PageData<CloudEvent> findCloudEvents(UUID tenantId, Long seqIdStart, Long seqIdEnd, TimePageLink pageLink);

    void cleanupEvents(long eventsTtl);

}
