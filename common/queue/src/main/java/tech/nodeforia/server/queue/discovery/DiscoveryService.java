// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.queue.discovery;

import tech.nodeforia.server.gen.transport.TransportProtos;

import java.util.List;

public interface DiscoveryService {

    List<TransportProtos.ServiceInfo> getOtherServers();

    boolean isMonolith();

    void setReady(boolean ready);

}
