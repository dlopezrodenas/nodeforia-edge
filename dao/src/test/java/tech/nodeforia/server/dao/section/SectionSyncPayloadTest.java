// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.dao.section;

import org.junit.jupiter.api.Test;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.SectionId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.section.Section;
import tech.nodeforia.server.common.data.section.SectionSyncPayload;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class SectionSyncPayloadTest {

    @Test
    void roundTripsSectionWithVersionAndTombstoneFlag() {
        Section section = new Section(new SectionId(UUID.fromString("cccccccc-0000-0000-0000-000000000501")));
        section.setTenantId(TenantId.fromUUID(UUID.fromString("aaaaaaaa-0000-0000-0000-000000000501")));
        section.setCustomerId(new CustomerId(UUID.fromString("bbbbbbbb-0000-0000-0000-000000000501")));
        section.setName("Planta");
        section.setVersion(7L);
        section.setCreatedTime(123456L);

        SectionSyncPayload payload = SectionSyncPayload.fromSection(section, true);
        String json = JacksonUtil.toString(payload);
        SectionSyncPayload parsed = JacksonUtil.fromString(json, SectionSyncPayload.class, true);

        assertThat(parsed.getId()).isEqualTo(section.getId());
        assertThat(parsed.getTenantId()).isEqualTo(section.getTenantId());
        assertThat(parsed.getCustomerId()).isEqualTo(section.getCustomerId());
        assertThat(parsed.getName()).isEqualTo("Planta");
        assertThat(parsed.getVersion()).isEqualTo(7L);
        assertThat(parsed.getCreatedTime()).isEqualTo(123456L);
        assertThat(parsed.isDeleted()).isTrue();

        Section restored = parsed.toSection();
        assertThat(restored.getDeleted()).isTrue();
        assertThat(restored.getVersion()).isEqualTo(7L);
    }

    @Test
    void copyConstructorPreservesTombstoneMetadata() {
        Section section = new Section(new SectionId(UUID.randomUUID()));
        section.setDeleted(true);
        section.setDeletedTime(999L);
        section.setVersion(3L);

        Section copy = new Section(section);

        assertThat(copy.getDeleted()).isTrue();
        assertThat(copy.getDeletedTime()).isEqualTo(999L);
        assertThat(copy.getVersion()).isEqualTo(3L);
    }
}
