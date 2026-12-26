// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.section;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import tech.nodeforia.server.common.data.BaseData;
import tech.nodeforia.server.common.data.HasCustomerId;
import tech.nodeforia.server.common.data.HasName;
import tech.nodeforia.server.common.data.HasTenantId;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.SectionId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.validation.Length;
import tech.nodeforia.server.common.data.validation.NoXss;

import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Data
@ToString
public class Section extends BaseData<SectionId> implements HasTenantId, HasCustomerId, HasName {

    @Schema(description = "JSON object with Tenant Id")
    private TenantId tenantId;

    @Schema(description = "JSON object with Customer Id")
    private CustomerId customerId;

    @Schema(description = "JSON object with parent Section Id")
    private SectionId parentSectionId;

    @NoXss
    @Length(fieldName = "name")
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, description = "Section name", example = "Planta Norte")
    private String name;

    @Schema(description = "Additional metadata for section")
    private JsonNode additionalInfo;

    @Schema(description = "Monotonic section revision used for bidirectional Edge synchronization")
    private Long version;

    @JsonIgnore
    private Long modifiedTime;

    @JsonIgnore
    private UUID mutationId;

    @JsonIgnore
    private boolean pendingUpload;

    @JsonIgnore
    private Boolean deleted;

    @JsonIgnore
    private Long deletedTime;

    public Section() {
        super();
    }

    public Section(SectionId id) {
        super(id);
    }

    public Section(Section section) {
        super(section);
        this.tenantId = section.tenantId;
        this.customerId = section.customerId;
        this.parentSectionId = section.parentSectionId;
        this.name = section.name;
        this.additionalInfo = section.additionalInfo;
        this.version = section.version;
        this.modifiedTime = section.modifiedTime;
        this.mutationId = section.mutationId;
        this.pendingUpload = section.pendingUpload;
        this.deleted = section.deleted;
        this.deletedTime = section.deletedTime;
    }
}
