// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.cloud;

import tech.nodeforia.server.common.msg.queue.TbCallback;
import tech.nodeforia.server.gen.transport.TransportProtos;

public interface CloudNotificationService {

    void pushNotificationToCloud(TransportProtos.CloudNotificationMsgProto cloudNotificationMsg, TbCallback callback);

}
