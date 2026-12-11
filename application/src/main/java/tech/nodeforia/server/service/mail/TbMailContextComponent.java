// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.mail;

import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import tech.nodeforia.server.dao.settings.AdminSettingsService;

@Component
@Data
@Lazy
public class TbMailContextComponent {

    @Autowired
    private AdminSettingsService adminSettingsService;
}