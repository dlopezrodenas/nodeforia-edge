// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.repository.config.BootstrapMode;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import tech.nodeforia.server.dao.util.SqlTsDao;
import tech.nodeforia.server.dao.util.TbAutoConfiguration;

@Configuration
@TbAutoConfiguration
@ComponentScan({"tech.nodeforia.server.dao.sqlts.sql", "tech.nodeforia.server.dao.sqlts.insert.sql"})
@EnableJpaRepositories(value = {"tech.nodeforia.server.dao.sqlts.ts", "tech.nodeforia.server.dao.sqlts.insert.sql"}, bootstrapMode = BootstrapMode.LAZY)
@EnableTransactionManagement
@SqlTsDao
public class SqlTsDaoConfig {

}
