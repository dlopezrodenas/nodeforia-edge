// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.transport.lwm2m.server.rpc;

import org.eclipse.leshan.core.ResponseCode;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.server.common.transport.TransportService;
import tech.nodeforia.server.gen.transport.TransportProtos;
import tech.nodeforia.server.transport.lwm2m.server.client.LwM2mClient;
import tech.nodeforia.server.transport.lwm2m.server.downlink.DownlinkRequestCallback;

public class RpcLinkSetCallback<R, T> extends RpcDownlinkRequestCallbackProxy<R, T> {

    public RpcLinkSetCallback(TransportService transportService, LwM2mClient client, TransportProtos.ToDeviceRpcRequestMsg requestMsg, DownlinkRequestCallback<R, T> callback) {
        super(transportService, client, requestMsg, callback);
    }

    @Override
    protected void sendRpcReplyOnSuccess(T response) {
        reply(LwM2MRpcResponseBody.builder().result(ResponseCode.CONTENT.getName()).value(JacksonUtil.toString(response)).build());
    }

}
