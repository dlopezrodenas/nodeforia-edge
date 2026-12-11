// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.mobile;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.stereotype.Service;
import tech.nodeforia.server.cache.CacheSpecsMap;
import tech.nodeforia.server.cache.RedisTbTransactionalCache;
import tech.nodeforia.server.cache.TBRedisCacheConfiguration;
import tech.nodeforia.server.cache.TbJsonRedisSerializer;
import tech.nodeforia.server.common.data.CacheConstants;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.mobile.qrCodeSettings.QrCodeSettings;

@ConditionalOnProperty(prefix = "cache", value = "type", havingValue = "redis")
@Service("QrCodeSettingsCache")
public class QrCodeSettingsRedisCache extends RedisTbTransactionalCache<TenantId, QrCodeSettings> {

    public QrCodeSettingsRedisCache(TBRedisCacheConfiguration configuration, CacheSpecsMap cacheSpecsMap, RedisConnectionFactory connectionFactory) {
        super(CacheConstants.QR_CODE_SETTINGS_CACHE, cacheSpecsMap, connectionFactory, configuration, new TbJsonRedisSerializer<>(QrCodeSettings.class));
    }
}
