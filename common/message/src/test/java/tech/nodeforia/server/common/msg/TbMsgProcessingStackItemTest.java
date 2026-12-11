// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.msg;

import org.junit.jupiter.api.Test;
import tech.nodeforia.server.common.data.JavaSerDesUtil;
import tech.nodeforia.server.common.data.id.RuleChainId;
import tech.nodeforia.server.common.data.id.RuleNodeId;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TbMsgProcessingStackItemTest {

    @Test
    void testSerialization() {
        TbMsgProcessingStackItem item = new TbMsgProcessingStackItem(new RuleChainId(UUID.randomUUID()), new RuleNodeId(UUID.randomUUID()));
        byte[] bytes = JavaSerDesUtil.encode(item);
        TbMsgProcessingStackItem itemDecoded = JavaSerDesUtil.decode(bytes);
        assertThat(item).isEqualTo(itemDecoded);
    }

}
