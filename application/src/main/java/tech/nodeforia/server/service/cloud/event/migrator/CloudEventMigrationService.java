// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.cloud.event.migrator;

public interface CloudEventMigrationService {

    boolean isMigrationRequired();
    void migrateUnprocessedEventToKafka();

}
