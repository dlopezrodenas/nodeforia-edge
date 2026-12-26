// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.controller;

import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tech.nodeforia.server.common.data.Customer;
import tech.nodeforia.server.common.data.exception.ThingsboardErrorCode;
import tech.nodeforia.server.common.data.exception.ThingsboardException;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.SectionId;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.page.PageLink;
import tech.nodeforia.server.common.data.security.Authority;
import tech.nodeforia.server.common.data.section.Section;
import tech.nodeforia.server.config.annotations.ApiOperation;
import tech.nodeforia.server.dao.section.SectionService;
import tech.nodeforia.server.queue.util.TbCoreComponent;
import tech.nodeforia.server.service.security.model.SecurityUser;
import tech.nodeforia.server.service.security.permission.Operation;
import tech.nodeforia.server.service.security.permission.UserRoleCapability;
import tech.nodeforia.server.service.security.permission.UserRolePermissionService;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import static tech.nodeforia.server.controller.ControllerConstants.CUSTOMER_ID;
import static tech.nodeforia.server.controller.ControllerConstants.CUSTOMER_ID_PARAM_DESCRIPTION;
import static tech.nodeforia.server.controller.ControllerConstants.PAGE_NUMBER_DESCRIPTION;
import static tech.nodeforia.server.controller.ControllerConstants.PAGE_SIZE_DESCRIPTION;
import static tech.nodeforia.server.controller.ControllerConstants.SORT_ORDER_DESCRIPTION;
import static tech.nodeforia.server.controller.ControllerConstants.SORT_PROPERTY_DESCRIPTION;

@RestController
@TbCoreComponent
@RequestMapping("/api")
@RequiredArgsConstructor
public class SectionController extends BaseController {

    private final SectionService sectionService;
    private final UserRolePermissionService userRolePermissionService;

    @ApiOperation(value = "Create or update section (saveSection)")
    @PreAuthorize("hasAnyAuthority('TENANT_ADMIN', 'CUSTOMER_USER')")
    @PostMapping(value = "/section")
    public Section saveSection(@Parameter(description = "A JSON value representing section", required = true)
                               @RequestBody @Valid Section section) throws ThingsboardException {
        section.setTenantId(getTenantId());
        Customer customer = checkSectionMutationCustomer(section.getCustomerId(), Operation.READ);
        Section existing = null;
        if (section.getId() != null) {
            existing = checkSection(section.getId());
            if (!existing.getCustomerId().equals(customer.getId())) {
                throw new ThingsboardException("Section customer can not be changed", ThingsboardErrorCode.BAD_REQUEST_PARAMS);
            }
        }
        if (existing == null || !Objects.equals(existing.getParentSectionId(), section.getParentSectionId())) {
            requireVisible(section.getParentSectionId());
        }
        return sectionService.saveSection(getTenantId(), section);
    }

    @ApiOperation(value = "Get section by id (getSectionById)")
    @PreAuthorize("hasAnyAuthority('TENANT_ADMIN', 'CUSTOMER_USER')")
    @GetMapping(value = "/section/{sectionId}")
    public Section getSectionById(@PathVariable UUID sectionId) throws ThingsboardException {
        Section section = checkSection(new SectionId(sectionId));
        checkCustomerId(section.getCustomerId(), Operation.READ);
        return section;
    }

    @ApiOperation(value = "Delete section by id (deleteSection)")
    @PreAuthorize("hasAnyAuthority('TENANT_ADMIN', 'CUSTOMER_USER')")
    @DeleteMapping(value = "/section/{sectionId}")
    public void deleteSection(@PathVariable UUID sectionId) throws ThingsboardException {
        Section section = checkSection(new SectionId(sectionId));
        checkSectionMutationCustomer(section.getCustomerId(), Operation.DELETE);
        sectionService.deleteSectionById(getTenantId(), section.getId());
    }

    @ApiOperation(value = "Get customer sections with paging (getCustomerSections)")
    @PreAuthorize("hasAnyAuthority('TENANT_ADMIN', 'CUSTOMER_USER')")
    @GetMapping(value = "/customer/{customerId}/sections")
    public PageData<Section> getCustomerSections(@Parameter(description = CUSTOMER_ID_PARAM_DESCRIPTION)
                                                 @PathVariable(CUSTOMER_ID) String strCustomerId,
                                                 @Parameter(description = PAGE_SIZE_DESCRIPTION, required = true)
                                                 @RequestParam int pageSize,
                                                 @Parameter(description = PAGE_NUMBER_DESCRIPTION, required = true)
                                                 @RequestParam int page,
                                                 @Parameter(description = "Case-insensitive text search by section name")
                                                 @RequestParam(required = false) String textSearch,
                                                 @Parameter(description = SORT_PROPERTY_DESCRIPTION)
                                                 @RequestParam(required = false) String sortProperty,
                                                 @Parameter(description = SORT_ORDER_DESCRIPTION)
                                                 @RequestParam(required = false) String sortOrder) throws ThingsboardException {
        checkParameter(CUSTOMER_ID, strCustomerId);
        CustomerId customerId = new CustomerId(toUUID(strCustomerId));
        checkCustomerId(customerId, Operation.READ);
        PageLink pageLink = createPageLink(pageSize, page, textSearch, sortProperty, sortOrder);
        var tenantId = getTenantId();
        return scopedPage(pageLink, p -> sectionService.findByTenantIdAndCustomerId(tenantId, customerId, p),
                section -> Set.of(section.getId()));
    }

    @ApiOperation(value = "Get customer sections tree (getCustomerSectionsTree)")
    @PreAuthorize("hasAnyAuthority('TENANT_ADMIN', 'CUSTOMER_USER')")
    @GetMapping(value = "/customer/{customerId}/sections/tree")
    public List<Section> getCustomerSectionsTree(@Parameter(description = CUSTOMER_ID_PARAM_DESCRIPTION)
                                                 @PathVariable(CUSTOMER_ID) String strCustomerId) throws ThingsboardException {
        checkParameter(CUSTOMER_ID, strCustomerId);
        CustomerId customerId = new CustomerId(toUUID(strCustomerId));
        checkCustomerId(customerId, Operation.READ);
        var tree = sectionService.findTreeByTenantIdAndCustomerId(getTenantId(), customerId);
        var user = getCurrentUser();
        if (!user.isCustomerUser() || user.getSectionIds().isEmpty()) {
            return tree;
        }
        var scope = sectionScope.resolveSectionScopeIds(tree, user.getSectionIds());
        return tree.stream().filter(s -> scope.contains(s.getId().getId())).toList();
    }

    private void requireVisible(SectionId id) throws ThingsboardException {
        Set<UUID> scope = currentSectionScope();
        if (scope != null && (id == null || !scope.contains(id.getId()))) {
            throw new ThingsboardException("Section outside user scope", ThingsboardErrorCode.PERMISSION_DENIED);
        }
    }

    private Section checkSection(SectionId sectionId) throws ThingsboardException {
        requireVisible(sectionId);
        Section section = sectionService.findSectionById(getTenantId(), sectionId);
        return checkNotNull(section, "Section with id [" + sectionId + "] is not found");
    }

    private Customer checkSectionMutationCustomer(CustomerId customerId, Operation tenantOperation) throws ThingsboardException {
        SecurityUser currentUser = getCurrentUser();
        if (Authority.TENANT_ADMIN.equals(currentUser.getAuthority())
                && userRolePermissionService.hasCapability(currentUser, UserRoleCapability.MANAGE_SECTIONS)) {
            return checkCustomerId(customerId, tenantOperation);
        }
        if (!Authority.CUSTOMER_USER.equals(currentUser.getAuthority())
                || !userRolePermissionService.hasCapability(currentUser, UserRoleCapability.MANAGE_SECTIONS)
                || currentUser.getCustomerId() == null
                || !currentUser.getCustomerId().equals(customerId)) {
            throw new ThingsboardException("You don't have permission to manage sections for this customer!",
                    ThingsboardErrorCode.PERMISSION_DENIED);
        }
        return checkCustomerId(customerId, Operation.READ);
    }
}
