// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.model.sql;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Data;
import tech.nodeforia.server.dao.model.ModelConstants;

import java.io.Serializable;
import java.util.UUID;

@Data
@Embeddable
public class DashboardSectionAssignmentEmbeddable implements Serializable {

    private static final long serialVersionUID = -7939749455064744368L;

    @Column(name = ModelConstants.CUSTOMER_ID_PROPERTY, columnDefinition = "uuid", nullable = false)
    private UUID customerId;

    @Column(name = ModelConstants.SECTION_ID_PROPERTY, columnDefinition = "uuid", nullable = false)
    private UUID sectionId;

    public DashboardSectionAssignmentEmbeddable() {
    }

    public DashboardSectionAssignmentEmbeddable(UUID customerId, UUID sectionId) {
        this.customerId = customerId;
        this.sectionId = sectionId;
    }
}
