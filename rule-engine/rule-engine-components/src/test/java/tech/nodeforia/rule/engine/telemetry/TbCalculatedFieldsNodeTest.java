// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.rule.engine.telemetry;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.rule.engine.api.AttributesSaveRequest;
import tech.nodeforia.rule.engine.api.EmptyNodeConfiguration;
import tech.nodeforia.rule.engine.api.RuleEngineTelemetryService;
import tech.nodeforia.rule.engine.api.TbContext;
import tech.nodeforia.rule.engine.api.TbNodeConfiguration;
import tech.nodeforia.rule.engine.api.TimeseriesSaveRequest;
import tech.nodeforia.server.common.data.AttributeScope;
import tech.nodeforia.server.common.data.id.DeviceId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.msg.TbMsgType;
import tech.nodeforia.server.common.msg.TbMsg;
import tech.nodeforia.server.common.msg.TbMsgMetaData;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.assertArg;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class TbCalculatedFieldsNodeTest {

    final TenantId tenantId = TenantId.fromUUID(UUID.fromString("7361ca62-7688-4d78-b374-bc3d77e12dba"));
    final DeviceId deviceId = new DeviceId(UUID.fromString("21c55f8d-0c5c-47b3-a344-9657e194b0f6"));

    @Spy
    TbCalculatedFieldsNode node;

    @Mock
    TbContext ctxMock;
    @Mock
    RuleEngineTelemetryService telemetryServiceMock;

    @BeforeEach
    void setUp() {
        lenient().when(ctxMock.getTenantId()).thenReturn(tenantId);
        lenient().when(ctxMock.getTelemetryService()).thenReturn(telemetryServiceMock);
        var config = new EmptyNodeConfiguration().defaultConfiguration();
        node.init(ctxMock, new TbNodeConfiguration(JacksonUtil.valueToTree(config)));
    }

    @ParameterizedTest
    @EnumSource(TbMsgType.class)
    void givenInvalidMsgType_whenOnMsg_thenTellFailure(TbMsgType msgType) {
        if (TbMsgType.POST_TELEMETRY_REQUEST == msgType || TbMsgType.POST_ATTRIBUTES_REQUEST == msgType) {
            return;
        }

        // GIVEN
        var msg = TbMsg.newMsg()
                .type(msgType)
                .originator(deviceId)
                .data(JacksonUtil.newObjectNode().put("temperature", 22.3).toString())
                .metaData(TbMsgMetaData.EMPTY)
                .build();

        // WHEN
        node.onMsg(ctxMock, msg);

        // THEN
        ArgumentCaptor<Throwable> actualError = ArgumentCaptor.forClass(Throwable.class);
        then(ctxMock).should().tellFailure(eq(msg), actualError.capture());
        assertThat(actualError.getValue())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Unsupported msg type: " + msg.getType());
    }

    @Test
    void givenTelemetryMsg_whenOnMsg_thenPushToTelemetryService() {
        // GIVEN
        var msg = TbMsg.newMsg()
                .type(TbMsgType.POST_TELEMETRY_REQUEST)
                .originator(deviceId)
                .data(JacksonUtil.newObjectNode().put("temperature", 22.3).toString())
                .metaData(TbMsgMetaData.EMPTY)
                .build();

        // WHEN
        node.onMsg(ctxMock, msg);

        // THEN
        then(telemetryServiceMock).should().saveTimeseries(assertArg(
                actualSaveRequest -> assertThat(actualSaveRequest.getStrategy()).isEqualTo(TimeseriesSaveRequest.Strategy.CF_ONLY)
        ));
    }

    @ParameterizedTest
    @ValueSource(strings = {"POST_TELEMETRY_REQUEST", "POST_ATTRIBUTES_REQUEST"})
    void givenEmptyTelemetryOrAttributesMsg_whenOnMsg_thenTellSuccess(String msgType) {
        // GIVEN
        var msg = TbMsg.newMsg()
                .type(TbMsgType.valueOf(msgType))
                .originator(deviceId)
                .data(TbMsg.EMPTY_JSON_OBJECT)
                .metaData(TbMsgMetaData.EMPTY)
                .build();

        // WHEN
        node.onMsg(ctxMock, msg);

        // THEN
        then(ctxMock).should().tellSuccess(msg);
    }

    @Test
    void givenEmptyAttributeScope_whenOnMsg_thenTellFailure() {
        // GIVEN
        var msg = TbMsg.newMsg()
                .type(TbMsgType.POST_ATTRIBUTES_REQUEST)
                .originator(deviceId)
                .data(JacksonUtil.newObjectNode().put("active", true).toString())
                .metaData(TbMsgMetaData.EMPTY)
                .build();

        // WHEN
        node.onMsg(ctxMock, msg);

        // THEN
        ArgumentCaptor<Throwable> actualError = ArgumentCaptor.forClass(Throwable.class);
        then(ctxMock).should().tellFailure(eq(msg), actualError.capture());
        assertThat(actualError.getValue())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Attribute scope is missing");
    }

    @Test
    void givenInvalidAttributeScope_whenOnMsg_thenTellFailure() {
        // GIVEN
        String invalidScope = "INVALID_SCOPE";
        var msg = TbMsg.newMsg()
                .type(TbMsgType.POST_ATTRIBUTES_REQUEST)
                .originator(deviceId)
                .data(JacksonUtil.newObjectNode().put("active", true).toString())
                .metaData(new TbMsgMetaData(Map.of("scope", invalidScope)))
                .build();

        // WHEN
        node.onMsg(ctxMock, msg);

        // THEN
        ArgumentCaptor<Throwable> actualError = ArgumentCaptor.forClass(Throwable.class);
        then(ctxMock).should().tellFailure(eq(msg), actualError.capture());
        assertThat(actualError.getValue())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid attribute scope: " + invalidScope);
    }

    @Test
    void givenAttributesMsg_whenOnMsg_thenPushToTelemetryService() {
        // GIVEN
        var msg = TbMsg.newMsg()
                .type(TbMsgType.POST_ATTRIBUTES_REQUEST)
                .originator(deviceId)
                .data(JacksonUtil.newObjectNode().put("active", true).toString())
                .metaData(new TbMsgMetaData(Map.of("scope", AttributeScope.SERVER_SCOPE.name())))
                .build();

        // WHEN
        node.onMsg(ctxMock, msg);

        // THEN
        then(telemetryServiceMock).should().saveAttributes(assertArg(
                actualSaveRequest -> assertThat(actualSaveRequest.getStrategy()).isEqualTo(AttributesSaveRequest.Strategy.CF_ONLY)
        ));
    }

}
