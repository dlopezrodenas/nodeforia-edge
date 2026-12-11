// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.edge;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.stereotype.Service;
import tech.nodeforia.server.cache.CacheSpecsMap;
import tech.nodeforia.server.cache.RedisTbTransactionalCache;
import tech.nodeforia.server.cache.TBRedisCacheConfiguration;
import tech.nodeforia.server.cache.TbJsonRedisSerializer;
import tech.nodeforia.server.common.data.CacheConstants;
import tech.nodeforia.server.common.data.id.EdgeId;

@ConditionalOnProperty(prefix = "cache", value = "type", havingValue = "redis")
@Service("EdgeSessionCache")
public class EdgeSessionRedisCache extends RedisTbTransactionalCache<EdgeId, String> {

    public EdgeSessionRedisCache(TBRedisCacheConfiguration configuration, CacheSpecsMap cacheSpecsMap, RedisConnectionFactory connectionFactory) {
        super(CacheConstants.EDGE_SESSIONS_CACHE, cacheSpecsMap, connectionFactory, configuration, new TbJsonRedisSerializer<>(String.class));
    }

}
