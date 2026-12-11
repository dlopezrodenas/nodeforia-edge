// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.nodeforia.server.common.data.exception.ThingsboardException;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.trendz.TrendzSettings;
import tech.nodeforia.server.config.annotations.ApiOperation;
import tech.nodeforia.server.dao.trendz.TrendzSettingsService;
import tech.nodeforia.server.queue.util.TbCoreComponent;
import tech.nodeforia.server.service.security.model.SecurityUser;
import tech.nodeforia.server.service.security.permission.Operation;
import tech.nodeforia.server.service.security.permission.Resource;

import static tech.nodeforia.server.controller.ControllerConstants.MARKDOWN_CODE_BLOCK_END;
import static tech.nodeforia.server.controller.ControllerConstants.MARKDOWN_CODE_BLOCK_START;
import static tech.nodeforia.server.controller.ControllerConstants.NEW_LINE;
import static tech.nodeforia.server.controller.ControllerConstants.TENANT_AUTHORITY_PARAGRAPH;
import static tech.nodeforia.server.controller.ControllerConstants.TENANT_OR_CUSTOMER_AUTHORITY_PARAGRAPH;

@RestController
@TbCoreComponent
@RequiredArgsConstructor
@RequestMapping("/api")
public class TrendzController extends BaseController {

    private final TrendzSettingsService trendzSettingsService;

    @ApiOperation(value = "Save Trendz settings (saveTrendzSettings)",
            notes = "Saves Trendz settings for this tenant.\n" + NEW_LINE +
                    "Here is an example of the Trendz settings:\n" +
                    MARKDOWN_CODE_BLOCK_START +
                    "{\n" +
                    "  \"enabled\": true,\n" +
                    "  \"baseUrl\": \"https://some.domain.com:18888/also_necessary_prefix\"\n" +
                    "}" +
                    MARKDOWN_CODE_BLOCK_END +
                    TENANT_AUTHORITY_PARAGRAPH)
    @PostMapping("/trendz/settings")
    @PreAuthorize("hasAnyAuthority('TENANT_ADMIN')")
    public TrendzSettings saveTrendzSettings(@RequestBody TrendzSettings trendzSettings,
                                             @AuthenticationPrincipal SecurityUser user) throws ThingsboardException {
        accessControlService.checkPermission(user, Resource.ADMIN_SETTINGS, Operation.WRITE);
        TenantId tenantId = user.getTenantId();
        trendzSettingsService.saveTrendzSettings(tenantId, trendzSettings);
        return trendzSettings;
    }

    @ApiOperation(value = "Get Trendz Settings (getTrendzSettings)",
            notes = "Retrieves Trendz settings for this tenant." +
                    TENANT_OR_CUSTOMER_AUTHORITY_PARAGRAPH)
    @GetMapping("/trendz/settings")
    @PreAuthorize("hasAnyAuthority('TENANT_ADMIN', 'CUSTOMER_USER')")
    public TrendzSettings getTrendzSettings(@AuthenticationPrincipal SecurityUser user) {
        TenantId tenantId = user.getTenantId();
        return trendzSettingsService.findTrendzSettings(tenantId);
    }

}
