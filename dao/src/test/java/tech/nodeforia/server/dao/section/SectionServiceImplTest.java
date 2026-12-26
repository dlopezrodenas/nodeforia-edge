// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.section;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.SectionId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.section.Section;
import tech.nodeforia.server.dao.eventsourcing.DeleteEntityEvent;
import tech.nodeforia.server.dao.service.DataValidator;
import tech.nodeforia.server.exception.DataValidationException;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SectionServiceImplTest {

    private static final TenantId TENANT_ID = TenantId.fromUUID(UUID.fromString("aaaaaaaa-0000-0000-0000-000000000121"));
    private static final CustomerId CUSTOMER_ID = new CustomerId(UUID.fromString("bbbbbbbb-0000-0000-0000-000000000121"));
    private static final CustomerId OTHER_CUSTOMER_ID = new CustomerId(UUID.fromString("bbbbbbbb-0000-0000-0000-000000000122"));
    private static final SectionId ROOT_ID = new SectionId(UUID.fromString("cccccccc-0000-0000-0000-000000000121"));
    private static final SectionId CHILD_ID = new SectionId(UUID.fromString("cccccccc-0000-0000-0000-000000000122"));

    @Mock
    private SectionDao sectionDao;
    @Mock
    private DataValidator<Section> sectionValidator;
    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private SectionServiceImpl service;

    @Test
    void saveSection_rejectsMissingParent() {
        Section section = section(CHILD_ID, CUSTOMER_ID, ROOT_ID);
        given(sectionDao.findById(TENANT_ID, ROOT_ID.getId())).willReturn(null);

        assertThatThrownBy(() -> service.saveSection(TENANT_ID, section))
                .isInstanceOf(DataValidationException.class)
                .hasMessageContaining("Parent section does not exist");

        verify(sectionDao, never()).save(eq(TENANT_ID), any(Section.class));
    }

    @Test
    void saveSection_rejectsParentFromOtherCustomer() {
        Section section = section(CHILD_ID, CUSTOMER_ID, ROOT_ID);
        Section parent = section(ROOT_ID, OTHER_CUSTOMER_ID, null);
        given(sectionDao.findById(TENANT_ID, ROOT_ID.getId())).willReturn(parent);

        assertThatThrownBy(() -> service.saveSection(TENANT_ID, section))
                .isInstanceOf(DataValidationException.class)
                .hasMessageContaining("same customer");

        verify(sectionDao, never()).save(eq(TENANT_ID), any(Section.class));
    }

    @Test
    void saveSection_rejectsHierarchyCycle() {
        Section section = section(ROOT_ID, CUSTOMER_ID, CHILD_ID);
        Section parent = section(CHILD_ID, CUSTOMER_ID, ROOT_ID);
        given(sectionDao.findById(TENANT_ID, CHILD_ID.getId())).willReturn(parent);

        assertThatThrownBy(() -> service.saveSection(TENANT_ID, section))
                .isInstanceOf(DataValidationException.class)
                .hasMessageContaining("Hierarchy cycle is not allowed");

        verify(sectionDao, never()).save(eq(TENANT_ID), any(Section.class));
    }

    @Test
    void rejectsCycleBeyond64Levels() {
        var ancestors = new java.util.HashMap<UUID, Section>();
        SectionId parent = ROOT_ID;
        for (int i = 0; i < 66; i++) {
            Section next = section(new SectionId(UUID.randomUUID()), CUSTOMER_ID, parent);
            ancestors.put(next.getId().getId(), next);
            parent = next.getId();
        }
        given(sectionDao.findById(eq(TENANT_ID), any(UUID.class)))
                .willAnswer(invocation -> ancestors.get(invocation.getArgument(1)));
        Section root = section(ROOT_ID, CUSTOMER_ID, parent);
        assertThatThrownBy(() -> service.saveSection(TENANT_ID, root))
                .isInstanceOf(DataValidationException.class).hasMessageContaining("cycle");
        verify(sectionDao, never()).save(eq(TENANT_ID), any(Section.class));
    }

    @Test
    void saveSection_savesWhenParentIsValid() {
        Section section = section(CHILD_ID, CUSTOMER_ID, ROOT_ID);
        Section parent = section(ROOT_ID, CUSTOMER_ID, null);
        given(sectionDao.findById(TENANT_ID, ROOT_ID.getId())).willReturn(parent);
        given(sectionDao.save(TENANT_ID, section)).willReturn(section);

        Section saved = service.saveSection(TENANT_ID, section);

        assertThat(saved).isSameAs(section);
        verify(sectionDao).save(TENANT_ID, section);
    }

    @Test
    void saveSection_incrementsVersionOnExistingUpdate() {
        Section existing = section(CHILD_ID, CUSTOMER_ID, null);
        existing.setVersion(4L);
        existing.setCreatedTime(12345L);
        Section updated = section(CHILD_ID, CUSTOMER_ID, null);
        updated.setName("renamed");
        updated.setVersion(4L);
        given(sectionValidator.validate(eq(updated), any())).willReturn(existing);
        given(sectionDao.save(TENANT_ID, updated)).willReturn(updated);

        Section saved = service.saveSection(TENANT_ID, updated);

        assertThat(saved.getVersion()).isEqualTo(5L);
        assertThat(saved.getCreatedTime()).isEqualTo(12345L);
        verify(sectionDao).save(TENANT_ID, updated);
    }

    @Test
    void deleteSectionById_storesTombstone() {
        Section section = section(ROOT_ID, CUSTOMER_ID, null);
        section.setVersion(3L);
        given(sectionDao.findById(TENANT_ID, ROOT_ID.getId())).willReturn(section);
        given(sectionDao.findTreeByTenantIdAndCustomerId(TENANT_ID, CUSTOMER_ID)).willReturn(List.of(section));
        given(sectionDao.save(eq(TENANT_ID), any(Section.class))).willAnswer(invocation -> invocation.getArgument(1));

        service.deleteSectionById(TENANT_ID, ROOT_ID);

        verify(sectionDao, never()).removeById(TENANT_ID, ROOT_ID.getId());
        verify(sectionDao).save(eq(TENANT_ID), org.mockito.ArgumentMatchers.argThat(saved ->
                saved.getDeleted() != null && saved.getDeleted() && saved.getVersion() == 4L));
        verify(eventPublisher).publishEvent(any(DeleteEntityEvent.class));
    }

    @Test
    void deleteSectionById_rejectsIfSectionHasChildren() {
        Section parent = section(ROOT_ID, CUSTOMER_ID, null);
        Section child = section(CHILD_ID, CUSTOMER_ID, ROOT_ID);
        given(sectionDao.findById(TENANT_ID, ROOT_ID.getId())).willReturn(parent);
        given(sectionDao.findTreeByTenantIdAndCustomerId(TENANT_ID, CUSTOMER_ID)).willReturn(List.of(parent, child));

        assertThatThrownBy(() -> service.deleteSectionById(TENANT_ID, ROOT_ID))
                .isInstanceOf(DataValidationException.class)
                .hasMessageContaining("Section has child sections and cannot be deleted");

        verify(sectionDao, never()).removeById(TENANT_ID, ROOT_ID.getId());
        verify(sectionDao, never()).save(eq(TENANT_ID), any(Section.class));
    }

    @Test
    void applySectionSync_ignoresOlderVersion() {
        Section existing = section(ROOT_ID, CUSTOMER_ID, null);
        existing.setVersion(5L);
        Section stale = section(ROOT_ID, CUSTOMER_ID, null);
        stale.setName("stale");
        stale.setVersion(4L);
        given(sectionDao.findByIdIncludingDeleted(TENANT_ID, ROOT_ID.getId())).willReturn(existing);

        Section result = service.applySectionSync(TENANT_ID, stale, false);

        assertThat(result).isSameAs(existing);
        verify(sectionDao, never()).save(eq(TENANT_ID), any(Section.class));
    }

    @Test
    void applySectionSync_deletionWinsOnEqualVersion() {
        Section existing = section(ROOT_ID, CUSTOMER_ID, null);
        existing.setVersion(2L);
        Section incomingDelete = section(ROOT_ID, CUSTOMER_ID, null);
        incomingDelete.setVersion(2L);
        given(sectionDao.findByIdIncludingDeleted(TENANT_ID, ROOT_ID.getId())).willReturn(existing);
        given(sectionDao.save(eq(TENANT_ID), any(Section.class))).willAnswer(invocation -> invocation.getArgument(1));

        Section result = service.applySectionSync(TENANT_ID, incomingDelete, true);

        assertThat(result.getDeleted()).isTrue();
        assertThat(result.getVersion()).isEqualTo(2L);
    }

    @Test
    void applySectionSync_doesNotResurrectTombstone() {
        Section tombstone = section(ROOT_ID, CUSTOMER_ID, null);
        tombstone.setVersion(2L);
        tombstone.setDeleted(true);
        Section offlineEdit = section(ROOT_ID, CUSTOMER_ID, null);
        offlineEdit.setName("edited offline");
        offlineEdit.setVersion(3L);
        given(sectionDao.findByIdIncludingDeleted(TENANT_ID, ROOT_ID.getId())).willReturn(tombstone);
        given(sectionDao.save(eq(TENANT_ID), any(Section.class))).willAnswer(invocation -> invocation.getArgument(1));

        Section result = service.applySectionSync(TENANT_ID, offlineEdit, false);

        assertThat(result.getDeleted()).isTrue();
        assertThat(result.getVersion()).isEqualTo(3L);
    }

    @Test
    void reconcileCustomerSections_tombstonesSectionsNotInSnapshot() {
        Section kept = section(ROOT_ID, CUSTOMER_ID, null);
        kept.setVersion(1L);
        Section removed = section(CHILD_ID, CUSTOMER_ID, null);
        removed.setVersion(2L);
        given(sectionDao.findTreeByTenantIdAndCustomerIdIncludingDeleted(TENANT_ID, CUSTOMER_ID))
                .willReturn(List.of(kept, removed));
        given(sectionDao.save(eq(TENANT_ID), any(Section.class))).willAnswer(invocation -> invocation.getArgument(1));

        service.reconcileCustomerSections(TENANT_ID, CUSTOMER_ID, Set.of(ROOT_ID.getId()));

        verify(sectionDao).save(eq(TENANT_ID), org.mockito.ArgumentMatchers.argThat(saved ->
                saved.getId().equals(CHILD_ID) && Boolean.TRUE.equals(saved.getDeleted()) && saved.getVersion() == 3L));
        verify(sectionDao, never()).save(eq(TENANT_ID), org.mockito.ArgumentMatchers.argThat(saved ->
                saved.getId().equals(ROOT_ID)));
    }

    @Test
    void saveSection_allowsReparentingWhenValid() {
        Section section = section(CHILD_ID, CUSTOMER_ID, ROOT_ID);
        Section newParent = section(new SectionId(UUID.fromString("cccccccc-0000-0000-0000-000000000123")), CUSTOMER_ID, null);
        given(sectionDao.findById(TENANT_ID, ROOT_ID.getId())).willReturn(newParent);
        given(sectionDao.save(TENANT_ID, section)).willReturn(section);

        Section saved = service.saveSection(TENANT_ID, section);

        assertThat(saved).isSameAs(section);
        verify(sectionDao).save(TENANT_ID, section);
    }

    private static Section section(SectionId id, CustomerId customerId, SectionId parentId) {
        Section section = new Section(id);
        section.setTenantId(TENANT_ID);
        section.setCustomerId(customerId);
        section.setParentSectionId(parentId);
        section.setName("section-" + id.getId());
        return section;
    }
}
