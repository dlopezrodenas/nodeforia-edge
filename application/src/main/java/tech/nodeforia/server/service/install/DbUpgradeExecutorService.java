// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.install;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import tech.nodeforia.server.service.executors.DbCallbackExecutorService;

@Component
@Profile("install")
public class DbUpgradeExecutorService extends DbCallbackExecutorService {

}
