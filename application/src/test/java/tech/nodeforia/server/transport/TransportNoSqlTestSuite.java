// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.transport;

import org.junit.extensions.cpsuite.ClasspathSuite;
import org.junit.runner.RunWith;
import tech.nodeforia.server.dao.AbstractNoSqlContainer;

// edge-only: NoSQL is not supported on edge
// @RunWith(ClasspathSuite.class)
@ClasspathSuite.ClassnameFilters({
        "tech.nodeforia.server.transport.*.telemetry.timeseries.nosql.*Test",
})
public class TransportNoSqlTestSuite extends AbstractNoSqlContainer {

}
