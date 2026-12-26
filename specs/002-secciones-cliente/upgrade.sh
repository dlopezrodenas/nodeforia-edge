#!/usr/bin/env bash
# SPDX-FileCopyrightText: Copyright The NodeForIA Authors
# SPDX-License-Identifier: Apache-2.0
set -euo pipefail
cd "$(git rev-parse --show-toplevel)"
db=$(docker run --network none --rm -d --tmpfs /var/lib/postgresql/data \
    -e POSTGRES_HOST_AUTH_METHOD=trust postgres:16-alpine)
trap 'docker rm -f "$db" >/dev/null' EXIT
for i in {1..60}; do
    if docker exec "$db" pg_isready -h 127.0.0.1 -U postgres >/dev/null; then break; fi
    sleep 1
done
sql() { docker exec -i "$db" psql -q -U postgres -d "$1" -v ON_ERROR_STOP=1; }
for name in clean old restored; do docker exec "$db" createdb -U postgres "$name"; done
schema=dao/src/main/resources/sql/schema-entities.sql
sql clean < "$schema"
sql clean < dao/src/main/resources/sql/schema-entities-idx.sql
sql clean < dao/src/test/resources/sql/section-schema.sql
echo CLEAN_OK
git show 9280e2514a:"$schema" | sql old
sql old <<'SQL'
INSERT INTO tb_user(id, created_time) VALUES (gen_random_uuid(), 77);
INSERT INTO customer(id, created_time, tenant_id, title) VALUES (gen_random_uuid(), 78, gen_random_uuid(), 'C0');
INSERT INTO edge(id, created_time, customer_id, tenant_id, name, version)
SELECT gen_random_uuid(), 79, id, tenant_id, 'E0', 7 FROM customer WHERE title='C0';
SQL
docker exec "$db" pg_dump -U postgres -Fc old | docker exec -i "$db" pg_restore -U postgres -d restored --exit-on-error
for i in 1 2; do sql restored < application/src/main/data/upgrade/basic/schema_update.sql; done
sql restored < dao/src/test/resources/sql/section-schema.sql
sql restored <<'SQL'
DO $$ BEGIN
    ASSERT EXISTS (SELECT FROM tb_user WHERE created_time=77 AND user_role IS NULL);
    ASSERT EXISTS (SELECT FROM edge e JOIN customer c ON e.customer_id=c.id AND e.tenant_id=c.tenant_id
                   WHERE c.title='C0' AND e.name='E0' AND e.version=7 AND e.section_id IS NULL);
END $$;
SQL
echo UPGRADE_OK
