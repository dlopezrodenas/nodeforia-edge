// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.transport.lwm2m.security.cid;

import lombok.extern.slf4j.Slf4j;
import org.springframework.test.context.TestPropertySource;
import tech.nodeforia.server.dao.service.DaoSqlTest;


@TestPropertySource(properties = {
        "transport.lwm2m.dtls.connection_id_length="
})

@DaoSqlTest
@Slf4j
public abstract class AbstractSecurityLwM2MIntegrationDtlsCidLengthNullTest extends AbstractSecurityLwM2MIntegrationDtlsCidLengthTest {

    private static final Integer  serverDtlsCidLength = null;

    protected void  testNoSecDtlsCidLength(Integer dtlsCidLength) throws Exception {
        testNoSecDtlsCidLength(dtlsCidLength, serverDtlsCidLength);
    }
    protected void  testPskDtlsCidLength(Integer dtlsCidLength) throws Exception {
        testPskDtlsCidLength(dtlsCidLength, serverDtlsCidLength);
    }
}
