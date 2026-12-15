// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.edge;

import org.junit.Assert;
import org.junit.Test;
import tech.nodeforia.edge.rpc.EdgeVersionComparator;
import tech.nodeforia.server.gen.edge.v1.EdgeVersion;

public class EdgeLatestVersionTest {

    @Test
    public void latestProtocolVersionRemainsCompatibleWithTheServer() {
        // The NodeForIA distribution version is independent of the negotiated RPC protocol.
        Assert.assertEquals(EdgeVersion.V_4_3_1_9, EdgeVersionComparator.getNewestEdgeVersion());
        Assert.assertEquals(4319, EdgeVersion.V_4_3_1_9.getNumber());
    }

}
