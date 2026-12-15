// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.nodeforia.server.config.annotations.ApiOperation;
import tech.nodeforia.server.queue.util.TbCoreComponent;
import tech.nodeforia.server.service.ui.UiBrandingService;
import tech.nodeforia.server.service.ui.UiBrandingSettings;

@RestController
@TbCoreComponent
@RequestMapping("/api")
@RequiredArgsConstructor
public class UiSettingsController extends BaseController {

    private final UiBrandingService brandingService;

    @Value("${ui.help.base-url}")
    private String helpBaseUrl;

    @ApiOperation(value = "Get UI help base url (getHelpBaseUrl)",
            notes = "Get UI help base url used to fetch help assets. " +
                    "The actual value of the base url is configurable in the system configuration file.")
    @PreAuthorize("hasAnyAuthority('SYS_ADMIN', 'TENANT_ADMIN', 'CUSTOMER_USER')")
    @GetMapping(value = "/uiSettings/helpBaseUrl")
    public String getHelpBaseUrl() {
        return helpBaseUrl;
    }

    @ApiOperation(value = "Get UI branding settings (getBrandingSettings)",
            notes = "Returns public presentation settings for this Edge installation.")
    @GetMapping("/noauth/uiSettings/branding")
    public UiBrandingSettings getBrandingSettings() {
        return brandingService.getSettings();
    }
}
