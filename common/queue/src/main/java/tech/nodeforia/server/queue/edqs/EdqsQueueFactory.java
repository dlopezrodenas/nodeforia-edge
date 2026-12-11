// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.queue.edqs;

import tech.nodeforia.server.gen.transport.TransportProtos.FromEdqsMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToEdqsMsg;
import tech.nodeforia.server.queue.TbQueueAdmin;
import tech.nodeforia.server.queue.TbQueueConsumer;
import tech.nodeforia.server.queue.TbQueueHandler;
import tech.nodeforia.server.queue.TbQueueProducer;
import tech.nodeforia.server.queue.common.PartitionedQueueResponseTemplate;
import tech.nodeforia.server.queue.common.TbProtoQueueMsg;

public interface EdqsQueueFactory {

    TbQueueConsumer<TbProtoQueueMsg<ToEdqsMsg>> createEdqsEventsConsumer();

    TbQueueConsumer<TbProtoQueueMsg<ToEdqsMsg>> createEdqsEventsToBackupConsumer();

    TbQueueConsumer<TbProtoQueueMsg<ToEdqsMsg>> createEdqsStateConsumer();

    TbQueueProducer<TbProtoQueueMsg<ToEdqsMsg>> createEdqsStateProducer();

    PartitionedQueueResponseTemplate<TbProtoQueueMsg<ToEdqsMsg>, TbProtoQueueMsg<FromEdqsMsg>> createEdqsResponseTemplate(TbQueueHandler<TbProtoQueueMsg<ToEdqsMsg>, TbProtoQueueMsg<FromEdqsMsg>> handler);

    TbQueueAdmin getEdqsQueueAdmin();

}
