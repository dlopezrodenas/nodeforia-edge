// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.ai;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.stereotype.Component;
import tech.nodeforia.server.cache.CacheSpecsMap;
import tech.nodeforia.server.cache.TBRedisCacheConfiguration;
import tech.nodeforia.server.cache.TbJsonRedisSerializer;
import tech.nodeforia.server.cache.VersionedRedisTbCache;
import tech.nodeforia.server.common.data.CacheConstants;
import tech.nodeforia.server.common.data.ai.AiModel;

@Component("AiModelCache")
@ConditionalOnProperty(prefix = "cache", value = "type", havingValue = "redis")
class AiModelRedisCache extends VersionedRedisTbCache<AiModelCacheKey, AiModel> {

    AiModelRedisCache(TBRedisCacheConfiguration configuration, CacheSpecsMap cacheSpecsMap, RedisConnectionFactory connectionFactory) {
        super(CacheConstants.AI_MODEL_CACHE, cacheSpecsMap, connectionFactory, configuration, new TbJsonRedisSerializer<>(AiModel.class));
    }

}
