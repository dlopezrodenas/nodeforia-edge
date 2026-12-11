// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.dashboard;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import tech.nodeforia.server.cache.CaffeineTbTransactionalCache;
import tech.nodeforia.server.common.data.CacheConstants;
import tech.nodeforia.server.common.data.id.DashboardId;

@ConditionalOnProperty(prefix = "cache", value = "type", havingValue = "caffeine", matchIfMissing = true)
@Service("DashboardTitlesCache")
public class DashboardTitlesCaffeineCache extends CaffeineTbTransactionalCache<DashboardId, String> {

    public DashboardTitlesCaffeineCache(CacheManager cacheManager) {
        super(cacheManager, CacheConstants.DASHBOARD_TITLES_CACHE);
    }

}
