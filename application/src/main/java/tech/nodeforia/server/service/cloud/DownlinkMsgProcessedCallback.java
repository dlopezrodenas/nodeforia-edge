// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.cloud;

import com.google.common.util.concurrent.FutureCallback;
import lombok.extern.slf4j.Slf4j;
import tech.nodeforia.edge.rpc.EdgeRpcClient;
import tech.nodeforia.server.common.data.EdgeUtils;
import tech.nodeforia.server.gen.edge.v1.DownlinkMsg;
import tech.nodeforia.server.gen.edge.v1.DownlinkResponseMsg;
import tech.nodeforia.server.service.cloud.info.EdgeInfoHolder;

import java.util.List;

@Slf4j
public class DownlinkMsgProcessedCallback implements FutureCallback<List<Void>> {

    private final EdgeRpcClient client;
    private final EdgeInfoHolder edgeInfo;
    private final DownlinkMsg downlinkMsg;

    public DownlinkMsgProcessedCallback(EdgeRpcClient client, EdgeInfoHolder edgeInfo, DownlinkMsg downlinkMsg) {
        this.client = client;
        this.edgeInfo = edgeInfo;
        this.downlinkMsg = downlinkMsg;
    }

    @Override
    public void onSuccess(List<Void> result) {
        log.trace("[{}] DownlinkMsg has been processed successfully! DownlinkMsgId {}", edgeInfo.getRoutingKey(), downlinkMsg.getDownlinkMsgId());
        DownlinkResponseMsg downlinkResponseMsg = DownlinkResponseMsg.newBuilder()
                .setDownlinkMsgId(downlinkMsg.getDownlinkMsgId())
                .setSuccess(true).build();

        client.sendDownlinkResponseMsg(downlinkResponseMsg);
    }

    @Override
    public void onFailure(Throwable t) {
        log.error("[{}] Failed to process DownlinkMsg! DownlinkMsgId {}", edgeInfo.getRoutingKey(), downlinkMsg.getDownlinkMsgId());
        String errorMsg = EdgeUtils.createErrorMsgFromRootCauseAndStackTrace(t);
        DownlinkResponseMsg downlinkResponseMsg = DownlinkResponseMsg.newBuilder()
                .setDownlinkMsgId(downlinkMsg.getDownlinkMsgId())
                .setSuccess(false).setErrorMsg(errorMsg).build();

        client.sendDownlinkResponseMsg(downlinkResponseMsg);
    }
}
