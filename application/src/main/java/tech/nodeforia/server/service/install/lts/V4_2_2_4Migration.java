// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.install.lts;

import org.springframework.stereotype.Component;
import tech.nodeforia.server.queue.util.TbCoreComponent;

@Component
@TbCoreComponent
public class V4_2_2_4Migration implements LtsMigration {

    @Override
    public String getVersion() {
        return "4.2.2.4";
    }

}
