// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.service.validator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.SectionId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.section.Section;
import tech.nodeforia.server.dao.customer.CustomerDao;
import tech.nodeforia.server.dao.section.SectionDao;
import tech.nodeforia.server.exception.DataValidationException;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SectionDataValidatorTest {

    private static final TenantId TENANT_ID = TenantId.fromUUID(UUID.fromString("aaaaaaaa-0000-0000-0000-000000000111"));
    private static final CustomerId CUSTOMER_ID = new CustomerId(UUID.fromString("bbbbbbbb-0000-0000-0000-000000000111"));
    private static final SectionId SECTION_ID = new SectionId(UUID.fromString("cccccccc-0000-0000-0000-000000000111"));
    private static final SectionId PARENT_ID = new SectionId(UUID.fromString("cccccccc-0000-0000-0000-000000000112"));

    @Mock
    private SectionDao sectionDao;
    @Mock
    private CustomerDao customerDao;

    private SectionDataValidator validator;

    @BeforeEach
    void setUp() {
        validator = spy(new SectionDataValidator(sectionDao, customerDao));
    }

    @Test
    void validateDataImpl_invokesValidateStringForName() {
        Section section = new Section(SECTION_ID);
        section.setTenantId(TENANT_ID);
        section.setCustomerId(CUSTOMER_ID);
        section.setName("Section A");

        validator.validateDataImpl(TENANT_ID, section);

        verify(validator).validateString("Section name", section.getName());
    }

    @Test
    void validateDataImpl_rejectsSelfParent() {
        Section section = new Section(SECTION_ID);
        section.setTenantId(TENANT_ID);
        section.setCustomerId(CUSTOMER_ID);
        section.setName("Section A");
        section.setParentSectionId(SECTION_ID);

        assertThatThrownBy(() -> validator.validateDataImpl(TENANT_ID, section))
                .isInstanceOf(DataValidationException.class)
                .hasMessageContaining("Section can't be parent of itself");
    }

    @Test
    void validateDataImpl_rejectsDuplicateNameOnSameHierarchyLevel() {
        Section section = new Section();
        section.setTenantId(TENANT_ID);
        section.setCustomerId(CUSTOMER_ID);
        section.setName("Section A");
        section.setParentSectionId(PARENT_ID);

        Section conflict = new Section(new SectionId(UUID.fromString("cccccccc-0000-0000-0000-000000000113")));
        given(sectionDao.findByTenantIdAndCustomerIdAndNameAndParent(TENANT_ID, CUSTOMER_ID, "Section A", PARENT_ID))
                .willReturn(conflict);

        assertThatThrownBy(() -> validator.validateDataImpl(TENANT_ID, section))
                .isInstanceOf(DataValidationException.class)
                .hasMessageContaining("already exists at this hierarchy level");
    }

    @Test
    void validateUpdate_rejectsNonExistingSection() {
        Section section = new Section(SECTION_ID);
        section.setTenantId(TENANT_ID);
        section.setCustomerId(CUSTOMER_ID);
        section.setName("Section A");

        given(sectionDao.findById(TENANT_ID, SECTION_ID.getId())).willReturn(null);

        assertThatThrownBy(() -> validator.validateUpdate(TENANT_ID, section))
                .isInstanceOf(DataValidationException.class)
                .hasMessageContaining("Can't update non-existing section");
    }
}
