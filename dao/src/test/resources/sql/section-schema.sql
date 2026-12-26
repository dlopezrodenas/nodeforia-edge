-- SPDX-FileCopyrightText: Copyright The Thingsboard Authors
-- SPDX-FileCopyrightText: Copyright The NodeForIA Authors
-- SPDX-License-Identifier: Apache-2.0
-- Run with psql -v ON_ERROR_STOP=1 against a disposable clean or upgraded Edge database.
BEGIN;
DO $$
DECLARE
    tenant uuid := gen_random_uuid();
    customer_key uuid := gen_random_uuid();
    root uuid := gen_random_uuid();
    leaf uuid := gen_random_uuid();
    profile uuid := gen_random_uuid();
    entity uuid := gen_random_uuid();
BEGIN
    INSERT INTO customer(id, created_time, tenant_id) VALUES (customer_key, 1, tenant);
    INSERT INTO section(id, created_time, tenant_id, customer_id, name)
        VALUES (root, 1, tenant, customer_key, 'Root');
    INSERT INTO section(id, created_time, tenant_id, customer_id, name, parent_section_id, version)
        VALUES (leaf, 2, tenant, customer_key, 'Leaf', root, 9);
    INSERT INTO asset_profile(id, created_time) VALUES (profile, 1);
    INSERT INTO device_profile(id, created_time) VALUES (profile, 1);
    INSERT INTO asset(id, created_time, asset_profile_id) VALUES (entity, 1, profile);
    INSERT INTO device(id, created_time, device_profile_id) VALUES (entity, 1, profile);
    INSERT INTO dashboard(id, created_time) VALUES (entity, 1);
    INSERT INTO entity_view(id, created_time) VALUES (entity, 1);
    INSERT INTO tb_user(id, created_time, user_role) VALUES (entity, 1, 'CUSTOMER_VIEWER');
    INSERT INTO edge(id, created_time, customer_id, section_id) VALUES (entity, 1, customer_key, leaf);
    INSERT INTO asset_section(asset_id, section_id) VALUES (entity, leaf);
    INSERT INTO device_section(device_id, section_id) VALUES (entity, leaf);
    INSERT INTO entity_view_section(entity_view_id, section_id) VALUES (entity, leaf);
    INSERT INTO user_section(user_id, section_id) VALUES (entity, leaf);
    INSERT INTO dashboard_section(dashboard_id, customer_id, section_id) VALUES (entity, customer_key, leaf);

    ASSERT EXISTS (SELECT FROM section WHERE id = root AND version = 1 AND NOT deleted AND NOT pending_upload);
    UPDATE section SET modified_time = 123, mutation_id = entity, pending_upload = true WHERE id = leaf;
    ASSERT EXISTS (SELECT FROM section WHERE id = leaf AND modified_time = 123 AND mutation_id = entity AND pending_upload);
    ASSERT EXISTS (SELECT FROM section WHERE id = leaf AND parent_section_id = root AND version = 9);
    ASSERT EXISTS (SELECT FROM edge WHERE id = entity AND section_id = leaf);
    ASSERT EXISTS (SELECT FROM tb_user WHERE id = entity AND user_role = 'CUSTOMER_VIEWER');
    DELETE FROM customer WHERE id = customer_key;
    ASSERT NOT EXISTS (SELECT FROM section WHERE customer_id = customer_key);
    ASSERT NOT EXISTS (SELECT FROM asset_section WHERE section_id = leaf);
    ASSERT NOT EXISTS (SELECT FROM device_section WHERE section_id = leaf);
    ASSERT NOT EXISTS (SELECT FROM entity_view_section WHERE section_id = leaf);
    ASSERT NOT EXISTS (SELECT FROM user_section WHERE section_id = leaf);
    ASSERT NOT EXISTS (SELECT FROM dashboard_section WHERE section_id = leaf);
END $$;
ROLLBACK;
