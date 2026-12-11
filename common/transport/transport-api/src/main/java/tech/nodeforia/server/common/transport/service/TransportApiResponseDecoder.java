// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.transport.service;

import tech.nodeforia.server.gen.transport.TransportProtos.TransportApiResponseMsg;
import tech.nodeforia.server.queue.TbQueueMsg;
import tech.nodeforia.server.queue.kafka.TbKafkaDecoder;

import java.io.IOException;

public class TransportApiResponseDecoder implements TbKafkaDecoder<TransportApiResponseMsg> {

    @Override
    public TransportApiResponseMsg decode(TbQueueMsg msg) throws IOException {
        return TransportApiResponseMsg.parseFrom(msg.getData());
    }
}
