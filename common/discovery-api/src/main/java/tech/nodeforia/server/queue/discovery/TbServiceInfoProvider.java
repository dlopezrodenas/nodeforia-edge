// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.queue.discovery;

import tech.nodeforia.server.common.msg.queue.ServiceType;
import tech.nodeforia.server.gen.transport.TransportProtos.ServiceInfo;

import java.util.Set;
import java.util.UUID;

public interface TbServiceInfoProvider {

    String getServiceId();

    String getServiceType();

    ServiceInfo getServiceInfo();

    boolean isMonolith();

    boolean isService(ServiceType serviceType);

    ServiceInfo generateNewServiceInfoWithCurrentSystemInfo();

    Set<UUID> getAssignedTenantProfiles();

    boolean setReady(boolean ready);

}
