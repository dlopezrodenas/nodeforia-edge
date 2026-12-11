// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.component;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.test.util.ReflectionTestUtils;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.rule.engine.action.TbLogNode;
import tech.nodeforia.server.common.data.rule.RuleNode;
import tech.nodeforia.server.common.data.util.ReflectionUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyRuleNodeTypeTest {

    private static final String LEGACY_LOG_NODE = "org.thingsboard.rule.engine.action.TbLogNode";
    private final AnnotationComponentDiscoveryService discovery = new AnnotationComponentDiscoveryService();

    @BeforeEach
    void discoverRuleNodes() {
        ReflectionTestUtils.setField(discovery, "scanPackages", new String[]{"tech.nodeforia.rule.engine.action"});
        ReflectionTestUtils.setField(discovery, "environment", new MockEnvironment().withProperty("spring.profiles.active", "install"));
        discovery.init();
    }

    @Test
    void resolvesRuleNodeMetadataFromStoredTypeWithoutRewritingIt() {
        RuleNode storedNode = JacksonUtil.fromString("{\"type\":\"" + LEGACY_LOG_NODE + "\"}", RuleNode.class, true);

        assertSame(discovery.getRuleNodeInfo(TbLogNode.class.getName()).orElseThrow(),
                discovery.getRuleNodeInfo(storedNode.getType()).orElseThrow());
        assertEquals(LEGACY_LOG_NODE, storedNode.getType());
        assertTrue(discovery.getRuleNodeInfo("org.thingsboard.rule.engine.action.UnknownNode").isEmpty());
    }

    @Test
    void readsClusteringModeFromLegacyType() throws Exception {
        String annotation = tech.nodeforia.rule.engine.api.RuleNode.class.getName();
        Object currentMode = ReflectionUtils.getAnnotationProperty(TbLogNode.class.getName(), annotation, "clusteringMode");

        assertEquals(currentMode, ReflectionUtils.getAnnotationProperty(LEGACY_LOG_NODE, annotation, "clusteringMode"));
    }
}
