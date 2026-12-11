// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.repository.config.BootstrapMode;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import tech.nodeforia.server.dao.util.TbAutoConfiguration;
import tech.nodeforia.server.dao.util.TimescaleDBTsLatestDao;

@Configuration
@TbAutoConfiguration
@ComponentScan({"tech.nodeforia.server.dao.sqlts.timescale"})
@EnableJpaRepositories(value = {"tech.nodeforia.server.dao.sqlts.insert.latest.sql", "tech.nodeforia.server.dao.sqlts.latest"}, bootstrapMode = BootstrapMode.LAZY)
@EnableTransactionManagement
@TimescaleDBTsLatestDao
public class TimescaleTsLatestDaoConfig {

}
