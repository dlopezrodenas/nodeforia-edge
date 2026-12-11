// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.transport;

import tech.nodeforia.server.common.data.TenantProfile;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.id.TenantProfileId;
import tech.nodeforia.server.common.transport.profile.TenantProfileUpdateResult;
import tech.nodeforia.server.gen.transport.TransportProtos;

import java.util.Set;

public interface TransportTenantProfileCache {

    TenantProfile get(TenantId tenantId);

    TenantProfileUpdateResult put(TransportProtos.TenantProfileProto proto);

    boolean put(TenantId tenantId, TenantProfileId profileId);

    Set<TenantId> remove(TenantProfileId profileId);

}
