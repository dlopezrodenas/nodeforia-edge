// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.SectionId;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

@Data
@Schema
public class DashboardSectionAssignment implements Serializable {

    private static final long serialVersionUID = -5198491788477719158L;

    @Schema(description = "JSON object with Customer Id that owns the sections.")
    private CustomerId customerId;

    @Schema(description = "List of sections assigned for the specified customer.")
    private Set<SectionId> sectionIds = new HashSet<>();
}
