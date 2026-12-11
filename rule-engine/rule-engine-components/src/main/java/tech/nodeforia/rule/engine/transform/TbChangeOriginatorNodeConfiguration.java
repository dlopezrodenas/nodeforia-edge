// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.rule.engine.transform;

import lombok.Data;
import tech.nodeforia.rule.engine.api.NodeConfiguration;
import tech.nodeforia.rule.engine.data.RelationsQuery;
import tech.nodeforia.server.common.data.relation.EntityRelation;
import tech.nodeforia.server.common.data.relation.EntitySearchDirection;
import tech.nodeforia.server.common.data.relation.RelationEntityTypeFilter;

import java.util.Collections;

import static tech.nodeforia.rule.engine.transform.OriginatorSource.CUSTOMER;

@Data
public class TbChangeOriginatorNodeConfiguration implements NodeConfiguration<TbChangeOriginatorNodeConfiguration> {

    private OriginatorSource originatorSource;
    private RelationsQuery relationsQuery;
    private String entityType;
    private String entityNamePattern;

    @Override
    public TbChangeOriginatorNodeConfiguration defaultConfiguration() {
        TbChangeOriginatorNodeConfiguration configuration = new TbChangeOriginatorNodeConfiguration();
        configuration.setOriginatorSource(CUSTOMER);

        RelationsQuery relationsQuery = new RelationsQuery();
        relationsQuery.setDirection(EntitySearchDirection.FROM);
        relationsQuery.setMaxLevel(1);
        RelationEntityTypeFilter relationEntityTypeFilter = new RelationEntityTypeFilter(EntityRelation.CONTAINS_TYPE, Collections.emptyList());
        relationsQuery.setFilters(Collections.singletonList(relationEntityTypeFilter));
        configuration.setRelationsQuery(relationsQuery);

        return configuration;
    }
}
