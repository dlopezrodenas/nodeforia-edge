// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.cache.resourceInfo;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import tech.nodeforia.server.cache.CaffeineTbTransactionalCache;
import tech.nodeforia.server.common.data.CacheConstants;
import tech.nodeforia.server.common.data.TbResourceInfo;


@ConditionalOnProperty(prefix = "cache", value = "type", havingValue = "caffeine", matchIfMissing = true)
@Service("ResourceInfoCache")
public class ResourceInfoCaffeineCache extends CaffeineTbTransactionalCache<ResourceInfoCacheKey, TbResourceInfo> {

    public ResourceInfoCaffeineCache(CacheManager cacheManager) {
        super(cacheManager, CacheConstants.RESOURCE_INFO_CACHE);
    }

}
