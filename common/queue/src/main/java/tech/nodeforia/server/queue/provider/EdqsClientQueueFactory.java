// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.queue.provider;

import tech.nodeforia.server.gen.transport.TransportProtos.FromEdqsMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToEdqsMsg;
import tech.nodeforia.server.queue.TbQueueProducer;
import tech.nodeforia.server.queue.TbQueueRequestTemplate;
import tech.nodeforia.server.queue.common.TbProtoQueueMsg;

public interface EdqsClientQueueFactory {

    TbQueueProducer<TbProtoQueueMsg<ToEdqsMsg>> createEdqsEventsProducer();

    TbQueueRequestTemplate<TbProtoQueueMsg<ToEdqsMsg>, TbProtoQueueMsg<FromEdqsMsg>> createEdqsRequestTemplate();

}
