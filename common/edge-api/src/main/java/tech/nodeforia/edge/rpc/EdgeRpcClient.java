// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.edge.rpc;

import tech.nodeforia.server.gen.edge.v1.DownlinkMsg;
import tech.nodeforia.server.gen.edge.v1.DownlinkResponseMsg;
import tech.nodeforia.server.gen.edge.v1.EdgeConfiguration;
import tech.nodeforia.server.gen.edge.v1.UplinkMsg;
import tech.nodeforia.server.gen.edge.v1.UplinkResponseMsg;

import java.util.function.Consumer;

public interface EdgeRpcClient {

    void connect(String integrationKey,
                 String integrationSecret,
                 Consumer<UplinkResponseMsg> onUplinkResponse,
                 Consumer<EdgeConfiguration> onEdgeUpdate,
                 Consumer<DownlinkMsg> onDownlink,
                 Consumer<Exception> onError);

    void disconnect(boolean onError) throws InterruptedException;

    boolean isConnected();

    void sendSyncRequestMsg(boolean fullSyncRequired);

    void sendUplinkMsg(UplinkMsg uplinkMsg);

    void sendDownlinkResponseMsg(DownlinkResponseMsg downlinkResponseMsg);

    int getServerMaxInboundMessageSize();

}
