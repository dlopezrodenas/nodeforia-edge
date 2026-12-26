// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.model.sql;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.SectionId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.section.Section;
import tech.nodeforia.server.dao.model.BaseSqlEntity;
import tech.nodeforia.server.dao.model.ModelConstants;
import tech.nodeforia.server.dao.util.mapping.JsonConverter;

import java.util.UUID;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = ModelConstants.SECTION_TABLE_NAME)
public class SectionEntity extends BaseSqlEntity<Section> {

    @Column(name = ModelConstants.SECTION_TENANT_ID_PROPERTY)
    private UUID tenantId;

    @Column(name = ModelConstants.SECTION_CUSTOMER_ID_PROPERTY)
    private UUID customerId;

    @Column(name = ModelConstants.SECTION_PARENT_ID_PROPERTY)
    private UUID parentSectionId;

    @Column(name = ModelConstants.SECTION_NAME_PROPERTY)
    private String name;

    @Column(name = ModelConstants.SECTION_SEARCH_TEXT_PROPERTY)
    private String searchText;

    @Convert(converter = JsonConverter.class)
    @Column(name = ModelConstants.SECTION_ADDITIONAL_INFO_PROPERTY)
    private JsonNode additionalInfo;

    @Column(name = ModelConstants.VERSION_PROPERTY)
    private Long version;

    @Column(name = "modified_time")
    private Long modifiedTime;

    @Column(name = "mutation_id")
    private UUID mutationId;

    @Column(name = "pending_upload")
    private boolean pendingUpload;

    @Column(name = ModelConstants.SECTION_DELETED_PROPERTY)
    private Boolean deleted;

    @Column(name = ModelConstants.SECTION_DELETED_TIME_PROPERTY)
    private Long deletedTime;

    public SectionEntity() {
        super();
    }

    public SectionEntity(Section section) {
        super(section);
        this.tenantId = getTenantUuid(section.getTenantId());
        this.customerId = getUuid(section.getCustomerId());
        this.parentSectionId = getUuid(section.getParentSectionId());
        this.name = section.getName();
        this.searchText = section.getName() != null ? section.getName().toLowerCase() : null;
        this.additionalInfo = section.getAdditionalInfo();
        this.version = section.getVersion() != null ? section.getVersion() : 1L;
        this.modifiedTime = section.getModifiedTime();
        this.mutationId = section.getMutationId();
        this.pendingUpload = section.isPendingUpload();
        this.deleted = Boolean.TRUE.equals(section.getDeleted());
        this.deletedTime = section.getDeletedTime();
    }

    @Override
    public Section toData() {
        Section section = new Section(new SectionId(id));
        section.setCreatedTime(createdTime);
        section.setTenantId(getTenantId(tenantId));
        section.setCustomerId(getEntityId(customerId, CustomerId::new));
        section.setParentSectionId(getEntityId(parentSectionId, SectionId::new));
        section.setName(name);
        section.setAdditionalInfo(additionalInfo);
        section.setVersion(version != null ? version : 1L);
        section.setModifiedTime(modifiedTime);
        section.setMutationId(mutationId);
        section.setPendingUpload(pendingUpload);
        section.setDeleted(Boolean.TRUE.equals(deleted));
        section.setDeletedTime(deletedTime);
        return section;
    }
}
