// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.cloud.info;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tech.nodeforia.server.gen.edge.v1.UplinkMsg;

import java.util.Collection;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

@Component
@Data
public class PendingUplinkMsgPackHolder {

    @Value("${cloud.uplink_pack_timeout_sec:60}")
    private long uplinkPackTimeoutSec;

    // Queue sequence, not random RPC ids, determines parent/child and assignment dependencies.
    private final Map<Integer, UplinkMsg> pendingMsgMap = new LinkedHashMap<>();
    private volatile CountDownLatch latch;

    public synchronized void markAsProcessed(Integer uplinkMsgId) {
        if (pendingMsgMap.remove(uplinkMsgId) != null) {
            latch.countDown();
        }
    }

    public void countDown() {
        latch.countDown();
    }

    public boolean awaitBatchCompletion() throws InterruptedException {
        return latch.await(uplinkPackTimeoutSec, TimeUnit.SECONDS);
    }

    public synchronized void startPendingBatch() {
        latch = new CountDownLatch(pendingMsgMap.size());
    }

    public LinkedBlockingQueue<UplinkMsg> getQueue() {
        return new LinkedBlockingQueue<>(getValues());
    }

    public synchronized Collection<UplinkMsg> getValues() {
        return List.copyOf(pendingMsgMap.values());
    }

    public synchronized void setNewPack(List<UplinkMsg> uplinkMsgPack) {
        pendingMsgMap.clear();
        uplinkMsgPack.forEach(msg -> pendingMsgMap.put(msg.getUplinkMsgId(), msg));
    }

    public synchronized void clear() {
        pendingMsgMap.clear();
    }

    public synchronized int getQueueSize() {
        return pendingMsgMap.size();
    }

    public synchronized boolean isQueueEmpty() {
        return pendingMsgMap.isEmpty();
    }
}
