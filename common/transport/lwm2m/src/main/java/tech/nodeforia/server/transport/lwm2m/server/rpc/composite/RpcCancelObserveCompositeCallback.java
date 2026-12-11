// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.transport.lwm2m.server.rpc.composite;

import org.eclipse.leshan.core.ResponseCode;
import tech.nodeforia.server.common.transport.TransportService;
import tech.nodeforia.server.gen.transport.TransportProtos;
import tech.nodeforia.server.transport.lwm2m.server.client.LwM2mClient;
import tech.nodeforia.server.transport.lwm2m.server.downlink.DownlinkRequestCallback;
import tech.nodeforia.server.transport.lwm2m.server.downlink.composite.TbLwM2MCancelObserveCompositeRequest;
import tech.nodeforia.server.transport.lwm2m.server.rpc.LwM2MRpcResponseBody;
import tech.nodeforia.server.transport.lwm2m.server.rpc.RpcDownlinkRequestCallbackProxy;

public class RpcCancelObserveCompositeCallback extends RpcDownlinkRequestCallbackProxy<TbLwM2MCancelObserveCompositeRequest, Integer> {

    public RpcCancelObserveCompositeCallback(TransportService transportService, LwM2mClient client, TransportProtos.ToDeviceRpcRequestMsg requestMsg, DownlinkRequestCallback<TbLwM2MCancelObserveCompositeRequest, Integer> callback) {
        super(transportService, client, requestMsg, callback);
    }

    @Override
    protected void sendRpcReplyOnSuccess(Integer response) {
        reply(LwM2MRpcResponseBody.builder().result(ResponseCode.CONTENT.getName()).value(response.toString()).build());
    }
}
