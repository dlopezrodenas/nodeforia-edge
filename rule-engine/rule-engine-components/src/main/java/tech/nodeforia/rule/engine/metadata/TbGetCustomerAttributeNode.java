// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.rule.engine.metadata;

import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.util.concurrent.ListenableFuture;
import tech.nodeforia.rule.engine.api.RuleNode;
import tech.nodeforia.rule.engine.api.TbContext;
import tech.nodeforia.rule.engine.api.TbNodeConfiguration;
import tech.nodeforia.rule.engine.api.TbNodeException;
import tech.nodeforia.rule.engine.api.util.TbNodeUtils;
import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.plugin.ComponentType;
import tech.nodeforia.server.common.data.util.TbPair;

import java.util.NoSuchElementException;

import static com.google.common.util.concurrent.Futures.immediateFuture;

@RuleNode(
        type = ComponentType.ENRICHMENT,
        name = "customer attributes",
        configClazz = TbGetEntityDataNodeConfiguration.class,
        version = 1,
        nodeDescription = "Adds message originator customer attributes or latest telemetry into message or message metadata",
        nodeDetails = "Useful in multi-customer solutions where each customer has a different configuration or threshold set " +
                "that is stored as customer attributes or telemetry data and used for dynamic message filtering, transformation, " +
                "or actions such as alarm creation if the threshold is exceeded.<br><br>" +
                "Output connections: <code>Success</code>, <code>Failure</code>.",
        configDirective = "tbEnrichmentNodeCustomerAttributesConfig",
        docUrl = "https://thingsboard.io/docs/user-guide/rule-engine-2-0/nodes/enrichment/customer-attributes/"
)
public class TbGetCustomerAttributeNode extends TbAbstractGetEntityDataNode<CustomerId> {

    @Override
    protected TbGetEntityDataNodeConfiguration loadNodeConfiguration(TbNodeConfiguration configuration) throws TbNodeException {
        var config = TbNodeUtils.convert(configuration, TbGetEntityDataNodeConfiguration.class);
        checkIfMappingIsNotEmptyOrElseThrow(config.getDataMapping());
        checkDataToFetchSupportedOrElseThrow(config.getDataToFetch());
        return config;
    }

    @Override
    protected ListenableFuture<CustomerId> findEntityAsync(TbContext ctx, EntityId originator) {
        if (originator.getEntityType() == EntityType.CUSTOMER) {
            return immediateFuture((CustomerId) originator);
        }
        return ctx.getEntityService().fetchEntityCustomerIdAsync(ctx.getTenantId(), originator)
                .transform(customerIdOpt -> {
                    if (customerIdOpt.isEmpty()) {
                        throw new NoSuchElementException("Originator not found");
                    }
                    if (customerIdOpt.get().isNullUid()) {
                        throw new IllegalStateException("Originator is not assigned to any customer");
                    }
                    return customerIdOpt.get();
                }, ctx.getDbCallbackExecutor());
    }

    @Override
    public TbPair<Boolean, JsonNode> upgrade(int fromVersion, JsonNode oldConfiguration) throws TbNodeException {
        return fromVersion == 0 ? upgradeToUseFetchToAndDataToFetch(oldConfiguration) : new TbPair<>(false, oldConfiguration);
    }

}
