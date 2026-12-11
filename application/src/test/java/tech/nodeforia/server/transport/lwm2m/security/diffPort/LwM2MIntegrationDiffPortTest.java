// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.transport.lwm2m.security.diffPort;

import org.junit.Test;
import tech.nodeforia.server.common.data.device.profile.Lwm2mDeviceProfileTransportConfiguration;

import static tech.nodeforia.server.common.data.device.credentials.lwm2m.LwM2MSecurityMode.NO_SEC;
import static tech.nodeforia.server.common.data.device.credentials.lwm2m.LwM2MSecurityMode.PSK;
import static tech.nodeforia.server.transport.lwm2m.Lwm2mTestHelper.LwM2MProfileBootstrapConfigType.NONE;

public class LwM2MIntegrationDiffPortTest extends AbstractLwM2MIntegrationDiffPortTest {

    @Test
    public void testWithNoSecConnectLwm2mSuccess_AfterRegistration_UpdateRegistrationFromDifferentPort_Ok() throws Exception {
        String awaitAlias = "await on client state (NoSec different port)";
        Lwm2mDeviceProfileTransportConfiguration transportConfiguration = getTransportConfiguration(OBSERVE_ATTRIBUTES_WITHOUT_PARAMS, getBootstrapSectionsServerCredentialsSecure(NO_SEC, NONE));
        initDeviceCredentialsNoSek();
        basicTestConnectionDifferentPort(
                transportConfiguration,
                awaitAlias);
    }
    @Test
    public void testWithPskConnectLwm2mSuccess_AfterRegistration_UpdateRegistrationFromDifferentPort_Ok() throws Exception {
        String awaitAlias = "await on client state (Psk different port)";
        Lwm2mDeviceProfileTransportConfiguration transportConfiguration = getTransportConfiguration(OBSERVE_ATTRIBUTES_WITHOUT_PARAMS, getBootstrapSectionsServerCredentialsSecure(PSK, NONE));
        initDeviceCredentialsPsk();
        basicTestConnectionDifferentPort(
                transportConfiguration,
                awaitAlias);
    }
}
