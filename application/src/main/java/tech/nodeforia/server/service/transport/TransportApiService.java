// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.transport;

import tech.nodeforia.server.gen.transport.TransportProtos.TransportApiRequestMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.TransportApiResponseMsg;
import tech.nodeforia.server.queue.TbQueueHandler;
import tech.nodeforia.server.queue.common.TbProtoQueueMsg;

/**
 * Created by ashvayka on 05.10.18.
 */
public interface TransportApiService extends TbQueueHandler<TbProtoQueueMsg<TransportApiRequestMsg>, TbProtoQueueMsg<TransportApiResponseMsg>> {
}
