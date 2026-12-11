// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.cloud.rpc;

import tech.nodeforia.server.gen.edge.v1.UplinkMsg;

public interface GrpcClientManager {

    void sendUplinkMsg(UplinkMsg msg);
    void establishRpcConnection();
    boolean isConnected();

}
