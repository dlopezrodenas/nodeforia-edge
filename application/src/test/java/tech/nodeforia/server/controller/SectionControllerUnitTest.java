// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tech.nodeforia.server.common.data.Customer;
import tech.nodeforia.server.common.data.exception.ThingsboardErrorCode;
import tech.nodeforia.server.common.data.exception.ThingsboardException;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.SectionId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.page.PageLink;
import tech.nodeforia.server.common.data.page.SortOrder;
import tech.nodeforia.server.common.data.security.Authority;
import tech.nodeforia.server.common.data.security.UserRole;
import tech.nodeforia.server.common.data.section.Section;
import tech.nodeforia.server.dao.section.SectionService;
import tech.nodeforia.server.service.security.model.SecurityUser;
import tech.nodeforia.server.service.security.permission.Operation;
import tech.nodeforia.server.service.security.permission.UserRolePermissionService;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SectionControllerUnitTest {

    private static final TenantId TENANT_ID = TenantId.fromUUID(UUID.fromString("aaaaaaaa-0000-0000-0000-000000000021"));
    private static final CustomerId CUSTOMER_ID = new CustomerId(UUID.fromString("bbbbbbbb-0000-0000-0000-000000000021"));
    private static final CustomerId OTHER_CUSTOMER_ID = new CustomerId(UUID.fromString("bbbbbbbb-0000-0000-0000-000000000022"));
    private static final SectionId SECTION_ID = new SectionId(UUID.fromString("cccccccc-0000-0000-0000-000000000021"));

    @Mock
    private SectionService sectionService;

    private final UserRolePermissionService userRolePermissionService = new UserRolePermissionService();

    private TestSectionController controller;

    @BeforeEach
    void setUp() {
        controller = new TestSectionController(sectionService, userRolePermissionService);
        controller.tenantId = TENANT_ID;
        controller.customer = new Customer(CUSTOMER_ID);
        controller.currentUser = securityUser(Authority.TENANT_ADMIN, null);
    }

    @Test
    @DisplayName("saveSection asigna tenant y persiste nueva seccion")
    void saveSection_assignsTenantAndPersists() throws Exception {
        Section section = new Section();
        section.setCustomerId(CUSTOMER_ID);
        section.setName("Planta Norte");

        when(sectionService.saveSection(eq(TENANT_ID), any(Section.class))).thenAnswer(invocation -> invocation.getArgument(1));

        Section saved = controller.saveSection(section);

        assertThat(saved.getTenantId()).isEqualTo(TENANT_ID);
        assertThat(saved.getCustomerId()).isEqualTo(CUSTOMER_ID);
        assertThat(controller.checkedCustomerId).isEqualTo(CUSTOMER_ID);
        assertThat(controller.checkedOperation).isEqualTo(Operation.READ);
        verify(sectionService).saveSection(TENANT_ID, section);
    }

    @Test
    @DisplayName("saveSection rechaza cambio de customer en update")
    void saveSection_rejectsCustomerChange() {
        Section section = new Section(SECTION_ID);
        section.setCustomerId(CUSTOMER_ID);
        section.setName("Planta Norte");

        Section existing = new Section(SECTION_ID);
        existing.setCustomerId(OTHER_CUSTOMER_ID);
        when(sectionService.findSectionById(TENANT_ID, SECTION_ID)).thenReturn(existing);

        assertThatThrownBy(() -> controller.saveSection(section))
                .isInstanceOf(ThingsboardException.class)
                .satisfies(throwable -> {
                    ThingsboardException exception = (ThingsboardException) throwable;
                    assertThat(exception.getErrorCode()).isEqualTo(ThingsboardErrorCode.BAD_REQUEST_PARAMS);
                    assertThat(exception.getMessage()).contains("Section customer can not be changed");
                });

        verify(sectionService, never()).saveSection(eq(TENANT_ID), any(Section.class));
    }

    @Test
    @DisplayName("getSectionById valida customer y devuelve seccion")
    void getSectionById_returnsSectionAfterCustomerCheck() throws Exception {
        Section section = new Section(SECTION_ID);
        section.setCustomerId(CUSTOMER_ID);
        when(sectionService.findSectionById(TENANT_ID, SECTION_ID)).thenReturn(section);

        Section result = controller.getSectionById(SECTION_ID.getId());

        assertThat(result).isSameAs(section);
        assertThat(controller.checkedCustomerId).isEqualTo(CUSTOMER_ID);
        assertThat(controller.checkedOperation).isEqualTo(Operation.READ);
    }

    @Test
    @DisplayName("deleteSection elimina la seccion validada")
    void deleteSection_deletesResolvedSection() throws Exception {
        Section section = new Section(SECTION_ID);
        section.setCustomerId(CUSTOMER_ID);
        when(sectionService.findSectionById(TENANT_ID, SECTION_ID)).thenReturn(section);

        controller.deleteSection(SECTION_ID.getId());

        assertThat(controller.checkedCustomerId).isEqualTo(CUSTOMER_ID);
        assertThat(controller.checkedOperation).isEqualTo(Operation.DELETE);
        verify(sectionService).deleteSectionById(TENANT_ID, SECTION_ID);
    }

    @Test
    @DisplayName("customer admin puede crear secciones de su propio customer")
    void saveSection_allowsCustomerAdminInOwnCustomer() throws Exception {
        controller.currentUser = securityUser(Authority.CUSTOMER_USER, CUSTOMER_ID);
        controller.currentUser.setUserRole(UserRole.CUSTOMER_ADMIN);
        Section section = new Section();
        section.setCustomerId(CUSTOMER_ID);
        section.setName("Planta cliente");
        when(sectionService.saveSection(eq(TENANT_ID), any(Section.class))).thenAnswer(invocation -> invocation.getArgument(1));

        Section saved = controller.saveSection(section);

        assertThat(saved).isSameAs(section);
        assertThat(controller.checkedCustomerId).isEqualTo(CUSTOMER_ID);
        assertThat(controller.checkedOperation).isEqualTo(Operation.READ);
        verify(sectionService).saveSection(TENANT_ID, section);
    }

    @Test
    @DisplayName("customer admin no puede crear secciones para otro customer")
    void saveSection_rejectsCustomerAdminFromOtherCustomer() {
        controller.currentUser = securityUser(Authority.CUSTOMER_USER, CUSTOMER_ID);
        controller.currentUser.setUserRole(UserRole.CUSTOMER_ADMIN);
        Section section = new Section();
        section.setCustomerId(OTHER_CUSTOMER_ID);
        section.setName("Seccion ajena");

        assertThatThrownBy(() -> controller.saveSection(section))
                .isInstanceOf(ThingsboardException.class)
                .satisfies(throwable -> assertThat(((ThingsboardException) throwable).getErrorCode())
                        .isEqualTo(ThingsboardErrorCode.PERMISSION_DENIED));
        verify(sectionService, never()).saveSection(eq(TENANT_ID), any(Section.class));
    }

    @Test
    @DisplayName("customer viewer no puede borrar secciones aunque pertenezcan a su customer")
    void deleteSection_rejectsCustomerUserWithoutManageSectionsCapability() {
        controller.currentUser = securityUser(Authority.CUSTOMER_USER, CUSTOMER_ID);
        controller.currentUser.setUserRole(UserRole.CUSTOMER_VIEWER);
        Section section = new Section(SECTION_ID);
        section.setCustomerId(CUSTOMER_ID);
        when(sectionService.findSectionById(TENANT_ID, SECTION_ID)).thenReturn(section);

        assertThatThrownBy(() -> controller.deleteSection(SECTION_ID.getId()))
                .isInstanceOf(ThingsboardException.class)
                .satisfies(throwable -> assertThat(((ThingsboardException) throwable).getErrorCode())
                        .isEqualTo(ThingsboardErrorCode.PERMISSION_DENIED));
        verify(sectionService, never()).deleteSectionById(TENANT_ID, SECTION_ID);
    }

    @Test
    @DisplayName("getCustomerSections crea PageLink y delega al servicio")
    void getCustomerSections_buildsPageLinkAndDelegates() throws Exception {
        PageData<Section> pageData = new PageData<>(List.of(new Section(SECTION_ID)), 1, 1, false);
        when(sectionService.findByTenantIdAndCustomerId(eq(TENANT_ID), eq(CUSTOMER_ID), any(PageLink.class))).thenReturn(pageData);

        PageData<Section> result = controller.getCustomerSections(CUSTOMER_ID.toString(), 20, 2, "norte", "name", "DESC");

        ArgumentCaptor<PageLink> pageLinkCaptor = ArgumentCaptor.forClass(PageLink.class);
        verify(sectionService).findByTenantIdAndCustomerId(eq(TENANT_ID), eq(CUSTOMER_ID), pageLinkCaptor.capture());
        PageLink pageLink = pageLinkCaptor.getValue();
        assertThat(result).isSameAs(pageData);
        assertThat(pageLink.getPageSize()).isEqualTo(20);
        assertThat(pageLink.getPage()).isEqualTo(2);
        assertThat(pageLink.getTextSearch()).isEqualTo("norte");
        assertThat(pageLink.getSortOrder()).isEqualTo(new SortOrder("name", SortOrder.Direction.DESC));
        assertThat(controller.checkedCustomerId).isEqualTo(CUSTOMER_ID);
        assertThat(controller.checkedOperation).isEqualTo(Operation.READ);
    }

    @Test
    @DisplayName("getCustomerSections rechaza sortOrder invalido")
    void getCustomerSections_rejectsInvalidSortOrder() {
        assertThatThrownBy(() -> controller.getCustomerSections(CUSTOMER_ID.toString(), 10, 0, null, "name", "BAD"))
                .isInstanceOf(ThingsboardException.class)
                .satisfies(throwable -> {
                    ThingsboardException exception = (ThingsboardException) throwable;
                    assertThat(exception.getErrorCode()).isEqualTo(ThingsboardErrorCode.BAD_REQUEST_PARAMS);
                    assertThat(exception.getMessage()).contains("Unsupported sort order");
                });
    }

    @Test
    @DisplayName("getCustomerSectionsTree rechaza customer vacio")
    void getCustomerSectionsTree_rejectsEmptyCustomerId() {
        assertThatThrownBy(() -> controller.getCustomerSectionsTree(""))
                .isInstanceOf(ThingsboardException.class)
                .satisfies(throwable -> {
                    ThingsboardException exception = (ThingsboardException) throwable;
                    assertThat(exception.getErrorCode()).isEqualTo(ThingsboardErrorCode.BAD_REQUEST_PARAMS);
                    assertThat(exception.getMessage()).contains("can't be empty");
                });
    }

    @Test
    @DisplayName("getCustomerSectionsTree delega al servicio con customer validado")
    void getCustomerSectionsTree_delegatesToService() throws Exception {
        List<Section> tree = List.of(new Section(SECTION_ID));
        when(sectionService.findTreeByTenantIdAndCustomerId(TENANT_ID, CUSTOMER_ID)).thenReturn(tree);

        List<Section> result = controller.getCustomerSectionsTree(CUSTOMER_ID.toString());

        assertThat(result).isSameAs(tree);
        assertThat(controller.checkedCustomerId).isEqualTo(CUSTOMER_ID);
        assertThat(controller.checkedOperation).isEqualTo(Operation.READ);
        verify(sectionService).findTreeByTenantIdAndCustomerId(TENANT_ID, CUSTOMER_ID);
    }

    private static final class TestSectionController extends SectionController {

        private TenantId tenantId;
        private Customer customer;
        private CustomerId checkedCustomerId;
        private Operation checkedOperation;

        private SecurityUser currentUser;

        private TestSectionController(SectionService sectionService, UserRolePermissionService userRolePermissionService) {
            super(sectionService, userRolePermissionService);
        }

        @Override
        protected TenantId getTenantId() {
            return tenantId;
        }

        @Override
        protected SecurityUser getCurrentUser() {
            return currentUser;
        }

        @Override
        Customer checkCustomerId(CustomerId customerId, Operation operation) {
            this.checkedCustomerId = customerId;
            this.checkedOperation = operation;
            return customer;
        }
    }

    private static SecurityUser securityUser(Authority authority, CustomerId customerId) {
        SecurityUser user = new SecurityUser();
        user.setAuthority(authority);
        user.setTenantId(TENANT_ID);
        user.setCustomerId(customerId);
        return user;
    }
}
