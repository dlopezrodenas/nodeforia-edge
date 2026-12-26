--
-- SPDX-FileCopyrightText: Copyright The Thingsboard Authors
-- SPDX-FileCopyrightText: Copyright The NodeForIA Authors
-- SPDX-License-Identifier: Apache-2.0
--

-- Runs before schema-entities.sql and the LTS schema migrations: reference only tables a released version already has.

-- UPDATE TENANT PROFILE CONFIGURATION START

UPDATE tenant_profile
SET profile_data = jsonb_set(
    profile_data,
    '{configuration}',
    jsonb_build_object(
        'minAllowedScheduledUpdateIntervalInSecForCF', 10,
        'maxRelationLevelPerCfArgument', 2,
        'maxRelatedEntitiesToReturnPerCfArgument', 100,
        'minAllowedDeduplicationIntervalInSecForCF', 10,
        'minAllowedAggregationIntervalInSecForCF', 60,
        'intermediateAggregationIntervalInSecForCF', 300,
        'cfReevaluationCheckInterval', 60,
        'alarmsReevaluationInterval', 60
    )
    ||
    jsonb_strip_nulls(profile_data -> 'configuration')
)
WHERE NOT (
    jsonb_strip_nulls(profile_data -> 'configuration') ?& ARRAY[
        'minAllowedScheduledUpdateIntervalInSecForCF',
        'maxRelationLevelPerCfArgument',
        'maxRelatedEntitiesToReturnPerCfArgument',
        'minAllowedDeduplicationIntervalInSecForCF',
        'minAllowedAggregationIntervalInSecForCF',
        'intermediateAggregationIntervalInSecForCF',
        'cfReevaluationCheckInterval',
        'alarmsReevaluationInterval'
    ]
);

-- UPDATE TENANT PROFILE CONFIGURATION END

-- CALCULATED FIELD UNIQUE CONSTRAINT UPDATE START

ALTER TABLE calculated_field DROP CONSTRAINT IF EXISTS calculated_field_unq_key;
ALTER TABLE calculated_field ADD CONSTRAINT calculated_field_unq_key UNIQUE (entity_id, type, name);

-- CALCULATED FIELD UNIQUE CONSTRAINT UPDATE END

-- CALCULATED FIELD OUTPUT STRATEGY UPDATE START

UPDATE calculated_field
SET configuration = jsonb_set(
        configuration::jsonb,
        '{output}',
        (configuration::jsonb -> 'output')
            || jsonb_build_object(
                'strategy',
                jsonb_build_object(
                        'type', 'RULE_CHAIN'
                )
               ),
        false
                    )
WHERE (configuration::jsonb -> 'output' -> 'strategy') IS NULL;

-- CALCULATED FIELD OUTPUT STRATEGY UPDATE END

-- REMOVAL OF CALCULATED FIELD LINKS PERSISTENCE START

DROP TABLE IF EXISTS calculated_field_link;
ANALYZE calculated_field;

-- REMOVAL OF CALCULATED FIELD LINKS PERSISTENCE END

-- SECTION HIERARCHY AND ASSIGNMENTS START (spec 002)

ALTER TABLE tb_user ADD COLUMN IF NOT EXISTS user_role varchar(64);
ALTER TABLE edge ADD COLUMN IF NOT EXISTS section_id uuid;

CREATE TABLE IF NOT EXISTS section (
    id uuid NOT NULL CONSTRAINT section_pkey PRIMARY KEY,
    created_time bigint NOT NULL,
    tenant_id uuid NOT NULL,
    customer_id uuid NOT NULL,
    parent_section_id uuid,
    name varchar(255) NOT NULL,
    search_text varchar(255),
    additional_info varchar,
    version BIGINT DEFAULT 1,
    deleted boolean NOT NULL DEFAULT false,
    deleted_time bigint,
    CONSTRAINT section_parent_fk FOREIGN KEY (parent_section_id) REFERENCES section(id) ON DELETE CASCADE,
    CONSTRAINT section_customer_fk FOREIGN KEY (customer_id) REFERENCES customer(id) ON DELETE CASCADE
);

ALTER TABLE section ADD COLUMN IF NOT EXISTS deleted boolean NOT NULL DEFAULT false;
ALTER TABLE section ADD COLUMN IF NOT EXISTS deleted_time bigint;
ALTER TABLE section ADD COLUMN IF NOT EXISTS modified_time bigint;
ALTER TABLE section ADD COLUMN IF NOT EXISTS mutation_id uuid;
ALTER TABLE section ADD COLUMN IF NOT EXISTS pending_upload boolean NOT NULL DEFAULT false;

CREATE TABLE IF NOT EXISTS dashboard_section (
    dashboard_id uuid NOT NULL,
    customer_id uuid NOT NULL,
    section_id uuid NOT NULL,
    CONSTRAINT dashboard_section_pkey PRIMARY KEY (dashboard_id, customer_id, section_id),
    CONSTRAINT dashboard_section_dashboard_fk FOREIGN KEY (dashboard_id) REFERENCES dashboard(id) ON DELETE CASCADE,
    CONSTRAINT dashboard_section_customer_fk FOREIGN KEY (customer_id) REFERENCES customer(id) ON DELETE CASCADE,
    CONSTRAINT dashboard_section_section_fk FOREIGN KEY (section_id) REFERENCES section(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS asset_section (
    asset_id uuid NOT NULL,
    section_id uuid NOT NULL,
    CONSTRAINT asset_section_pkey PRIMARY KEY (asset_id, section_id),
    CONSTRAINT asset_section_asset_fk FOREIGN KEY (asset_id) REFERENCES asset(id) ON DELETE CASCADE,
    CONSTRAINT asset_section_section_fk FOREIGN KEY (section_id) REFERENCES section(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS device_section (
    device_id uuid NOT NULL,
    section_id uuid NOT NULL,
    CONSTRAINT device_section_pkey PRIMARY KEY (device_id, section_id),
    CONSTRAINT device_section_device_fk FOREIGN KEY (device_id) REFERENCES device(id) ON DELETE CASCADE,
    CONSTRAINT device_section_section_fk FOREIGN KEY (section_id) REFERENCES section(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS user_section (
    user_id uuid NOT NULL,
    section_id uuid NOT NULL,
    CONSTRAINT user_section_pkey PRIMARY KEY (user_id, section_id),
    CONSTRAINT user_section_user_fk FOREIGN KEY (user_id) REFERENCES tb_user(id) ON DELETE CASCADE,
    CONSTRAINT user_section_section_fk FOREIGN KEY (section_id) REFERENCES section(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS entity_view_section (
    entity_view_id uuid NOT NULL,
    section_id uuid NOT NULL,
    CONSTRAINT entity_view_section_pkey PRIMARY KEY (entity_view_id, section_id),
    CONSTRAINT entity_view_section_entity_view_fk FOREIGN KEY (entity_view_id) REFERENCES entity_view(id) ON DELETE CASCADE,
    CONSTRAINT entity_view_section_section_fk FOREIGN KEY (section_id) REFERENCES section(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_asset_section_section_id ON asset_section(section_id);
CREATE INDEX IF NOT EXISTS idx_device_section_section_id ON device_section(section_id);
CREATE INDEX IF NOT EXISTS idx_entity_view_section_section_id ON entity_view_section(section_id);
CREATE INDEX IF NOT EXISTS idx_user_section_section_id ON user_section(section_id);
CREATE INDEX IF NOT EXISTS idx_section_tenant_customer_parent ON section(tenant_id, customer_id, parent_section_id);
CREATE INDEX IF NOT EXISTS idx_section_tenant_customer_search_text ON section(tenant_id, customer_id, search_text);
CREATE INDEX IF NOT EXISTS idx_dashboard_section_customer_section ON dashboard_section(customer_id, section_id);
CREATE INDEX IF NOT EXISTS idx_edge_tenant_customer_section ON edge(tenant_id, customer_id, section_id);

-- SECTION HIERARCHY AND ASSIGNMENTS END (spec 002)
