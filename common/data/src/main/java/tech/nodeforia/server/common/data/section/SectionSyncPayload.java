// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.section;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.SectionId;
import tech.nodeforia.server.common.data.id.TenantId;

import java.util.UUID;

/**
 * Wire payload used by the bidirectional section replication (SectionUpdateMsg / CloudEvent / EdgeEvent).
 * The field names mirror {@link Section} plus {@code deleted} so it is compatible with a plain Section JSON.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SectionSyncPayload {

    private SectionId id;
    private TenantId tenantId;
    private CustomerId customerId;
    private SectionId parentSectionId;
    private String name;
    private JsonNode additionalInfo;
    private Long version;
    private Long createdTime;
    private Long modifiedTime;
    private UUID mutationId;
    private boolean deleted;

    public static SectionSyncPayload fromSection(Section section, boolean deleted) {
        if (section == null) {
            return null;
        }
        SectionSyncPayload payload = new SectionSyncPayload();
        payload.setId(section.getId());
        payload.setTenantId(section.getTenantId());
        payload.setCustomerId(section.getCustomerId());
        payload.setParentSectionId(section.getParentSectionId());
        payload.setName(section.getName());
        payload.setAdditionalInfo(section.getAdditionalInfo());
        payload.setVersion(section.getVersion() != null ? section.getVersion() : 1L);
        payload.setCreatedTime(section.getCreatedTime());
        payload.setModifiedTime(section.getModifiedTime());
        payload.setMutationId(section.getMutationId());
        payload.setDeleted(deleted || Boolean.TRUE.equals(section.getDeleted()));
        return payload;
    }

    public Section toSection() {
        Section section = new Section();
        if (id != null) {
            section.setId(id);
        }
        section.setTenantId(tenantId);
        section.setCustomerId(customerId);
        section.setParentSectionId(parentSectionId);
        section.setName(name);
        section.setAdditionalInfo(additionalInfo);
        section.setVersion(version != null ? version : 1L);
        section.setCreatedTime(createdTime != null ? createdTime : 0L);
        section.setModifiedTime(modifiedTime);
        section.setMutationId(mutationId);
        section.setDeleted(deleted);
        return section;
    }
}
