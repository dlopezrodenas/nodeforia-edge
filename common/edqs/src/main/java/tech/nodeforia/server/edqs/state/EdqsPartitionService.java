// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.edqs.state;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.queue.discovery.HashPartitionService;
import tech.nodeforia.server.queue.edqs.EdqsConfig;
import tech.nodeforia.server.queue.edqs.EdqsConfig.EdqsPartitioningStrategy;

@Service
@RequiredArgsConstructor
public class EdqsPartitionService {

    private final HashPartitionService hashPartitionService;
    private final EdqsConfig edqsConfig;

    public Integer resolvePartition(TenantId tenantId, Object key) {
        if (edqsConfig.getPartitioningStrategy() == EdqsPartitioningStrategy.TENANT) {
            return hashPartitionService.resolvePartitionIndex(tenantId.getId(), edqsConfig.getPartitions());
        } else {
            if (key == null) {
                throw new IllegalArgumentException("Partitioning key is missing but partitioning strategy is not TENANT");
            }
            return hashPartitionService.resolvePartitionIndex(key.toString(), edqsConfig.getPartitions());
        }
    }

}
