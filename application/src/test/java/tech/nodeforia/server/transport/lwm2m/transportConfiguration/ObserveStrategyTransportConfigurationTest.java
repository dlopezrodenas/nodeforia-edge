// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.transport.lwm2m.transportConfiguration;

import org.junit.Assert;
import org.junit.Test;
import tech.nodeforia.server.common.data.device.profile.Lwm2mDeviceProfileTransportConfiguration;
import tech.nodeforia.server.transport.lwm2m.security.AbstractSecurityLwM2MIntegrationTest;

import static tech.nodeforia.server.common.data.device.profile.lwm2m.TelemetryObserveStrategy.COMPOSITE_ALL;
import static tech.nodeforia.server.common.data.device.profile.lwm2m.TelemetryObserveStrategy.SINGLE;
import static tech.nodeforia.server.transport.lwm2m.Lwm2mTestHelper.LwM2MProfileBootstrapConfigType.NONE;

public class ObserveStrategyTransportConfigurationTest extends AbstractSecurityLwM2MIntegrationTest {

    @Test
    public void testTransportConfigurationObserveStrategyBeforeParseNullAfterParseNotNull_STRATEGY_SINGLE() throws Exception {
        Lwm2mDeviceProfileTransportConfiguration transportConfiguration = getTransportConfiguration(TELEMETRY_WITHOUT_OBSERVE, getBootstrapServerCredentialsNoSec(NONE));
        Assert.assertNotNull(transportConfiguration.getObserveAttr().getObserveStrategy());
        Assert.assertEquals(SINGLE, transportConfiguration.getObserveAttr().getObserveStrategy());
    }

    @Test
    public void testTransportConfigurationObserveStrategyBeforeParseNotNullAfterParseNotNull_STRATEGY_COMPOSITE_ALL() throws Exception {
        Lwm2mDeviceProfileTransportConfiguration transportConfiguration = getTransportConfiguration(TELEMETRY_WITH_COMPOSITE_ALL_OBSERVE_ID_3_ID_19, getBootstrapServerCredentialsNoSec(NONE));
        Assert.assertNotNull(transportConfiguration.getObserveAttr().getObserveStrategy());
        Assert.assertEquals(COMPOSITE_ALL, transportConfiguration.getObserveAttr().getObserveStrategy());
    }
}
