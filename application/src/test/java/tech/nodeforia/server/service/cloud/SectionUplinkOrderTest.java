// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.cloud;

import org.junit.jupiter.api.Test;
import tech.nodeforia.server.gen.edge.v1.DeviceUpdateMsg;
import tech.nodeforia.server.gen.edge.v1.SectionUpdateMsg;
import tech.nodeforia.server.gen.edge.v1.UplinkMsg;
import tech.nodeforia.server.service.cloud.info.PendingUplinkMsgPackHolder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SectionUplinkOrderTest {
    @Test
    void preservesParentChildDeviceOrderAcrossRetries() {
        var parent = UplinkMsg.newBuilder().setUplinkMsgId(11)
                .addSectionUpdateMsg(SectionUpdateMsg.newBuilder().setIdLSB(1)).build();
        var child = UplinkMsg.newBuilder().setUplinkMsgId(7)
                .addSectionUpdateMsg(SectionUpdateMsg.newBuilder().setIdLSB(2)).build();
        var device = UplinkMsg.newBuilder().setUplinkMsgId(1)
                .addDeviceUpdateMsg(DeviceUpdateMsg.newBuilder().setIdLSB(3)).build();
        var pending = new PendingUplinkMsgPackHolder();
        pending.setNewPack(List.of(parent, child, device));
        assertThat(pending.getQueue()).containsExactly(parent, child, device);
        pending.startPendingBatch();
        pending.markAsProcessed(11);
        assertThat(pending.getQueue()).containsExactly(child, device);
    }
}
