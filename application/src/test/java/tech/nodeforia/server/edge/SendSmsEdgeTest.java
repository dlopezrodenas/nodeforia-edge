// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.edge;

import org.junit.Test;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.rule.engine.api.SmsService;
import tech.nodeforia.server.common.data.sms.config.TestSmsRequest;
import tech.nodeforia.server.dao.service.DaoSqlTest;
import tech.nodeforia.server.gen.edge.v1.SendSmsUplinkMsg;
import tech.nodeforia.server.service.sms.EdgeSmsRequest;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

/**
 * Verifies the send-sms uplink: when the Edge delegates an SMS send, the Cloud receives the
 * SendSmsUplinkMsg and invokes its SmsService (which resolves the config and transmits). Here the
 * EdgeImitator plays the Edge and sends the uplink; the Cloud's SmsService is mocked so we can assert the
 * delegated call arrives with the expected arguments (the Cloud, not the Edge, uses the tenant id of the
 * connected edge).
 */
@DaoSqlTest
public class SendSmsEdgeTest extends AbstractEdgeTest {

    @MockitoBean
    private SmsService smsService;

    @Test
    public void testSendSmsFromEdgeProcessedByCloud() throws Exception {
        EdgeSmsRequest request = EdgeSmsRequest.builder()
                .method(EdgeSmsRequest.SmsMethod.SEND_SMS)
                .numbers(new String[]{"+15551234567"})
                .message("Edge test message")
                .build();

        sendSmsUplink(request);

        verify(smsService, timeout(30000))
                .sendSms(eq(tenantId), isNull(), any(String[].class), eq("Edge test message"));
    }

    @Test
    public void testSendTestSmsFromEdgeProcessedByCloud() throws Exception {
        TestSmsRequest testSmsRequest = new TestSmsRequest();
        testSmsRequest.setNumberTo("+15551234567");
        testSmsRequest.setMessage("Test message");
        EdgeSmsRequest request = EdgeSmsRequest.builder()
                .method(EdgeSmsRequest.SmsMethod.SEND_TEST_SMS)
                .testSmsRequest(testSmsRequest)
                .build();

        sendSmsUplink(request);

        verify(smsService, timeout(30000)).sendTestSms(any(TestSmsRequest.class));
    }

    private void sendSmsUplink(EdgeSmsRequest request) throws Exception {
        SendSmsUplinkMsg sendSmsUplinkMsg = SendSmsUplinkMsg.newBuilder()
                .setTenantIdMSB(tenantId.getId().getMostSignificantBits())
                .setTenantIdLSB(tenantId.getId().getLeastSignificantBits())
                .setRequest(JacksonUtil.toString(request))
                .build();
        sendUplinkMsgAndWaitForResponse(builder -> builder.addSendSmsUplinkMsg(sendSmsUplinkMsg));
    }

}
