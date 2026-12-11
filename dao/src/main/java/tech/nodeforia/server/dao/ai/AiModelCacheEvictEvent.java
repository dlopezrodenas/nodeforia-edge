// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.ai;

import tech.nodeforia.server.common.data.ai.AiModel;

import static java.util.Objects.requireNonNull;
import static tech.nodeforia.server.dao.ai.AiModelCacheEvictEvent.Deleted;
import static tech.nodeforia.server.dao.ai.AiModelCacheEvictEvent.Saved;

sealed interface AiModelCacheEvictEvent permits Saved, Deleted {

    AiModelCacheKey cacheKey();

    record Saved(AiModelCacheKey cacheKey, AiModel savedModel) implements AiModelCacheEvictEvent {

        public Saved {
            requireNonNull(cacheKey);
            requireNonNull(savedModel);
        }

    }

    record Deleted(AiModelCacheKey cacheKey) implements AiModelCacheEvictEvent {

        public Deleted {
            requireNonNull(cacheKey);
        }

    }

}
