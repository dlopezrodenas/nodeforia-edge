// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.queue;

import tech.nodeforia.server.common.msg.queue.TopicPartitionInfo;

import java.util.Set;

public interface TbQueueResponseTemplate<Request extends TbQueueMsg, Response extends TbQueueMsg> {

    void subscribe();

    void subscribe(Set<TopicPartitionInfo> partitions);

    void launch(TbQueueHandler<Request, Response> handler);

    void stop();
}
