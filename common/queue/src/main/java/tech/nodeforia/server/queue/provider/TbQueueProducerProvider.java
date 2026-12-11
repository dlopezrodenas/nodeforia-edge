// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.queue.provider;

import tech.nodeforia.server.gen.transport.TransportProtos.ToCalculatedFieldMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToCalculatedFieldNotificationMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToCoreMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToCoreNotificationMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToEdgeEventNotificationMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToEdgeMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToEdgeNotificationMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToHousekeeperServiceMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToRuleEngineMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToRuleEngineNotificationMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToTransportMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToUsageStatsServiceMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToVersionControlServiceMsg;
import tech.nodeforia.server.queue.TbQueueProducer;
import tech.nodeforia.server.queue.common.TbProtoQueueMsg;

/**
 * Responsible for providing various Producers to other services.
 */
public interface TbQueueProducerProvider {

    /**
     * Used to push messages to instances of TB Transport Service
     *
     * @return
     */
    TbQueueProducer<TbProtoQueueMsg<ToTransportMsg>> getTransportNotificationsMsgProducer();

    /**
     * Used to push messages to instances of TB RuleEngine Service
     *
     * @return
     */
    TbQueueProducer<TbProtoQueueMsg<ToRuleEngineMsg>> getRuleEngineMsgProducer();

    /**
     * Used to push notifications to instances of TB RuleEngine Service
     *
     * @return
     */
    TbQueueProducer<TbProtoQueueMsg<ToRuleEngineNotificationMsg>> getRuleEngineNotificationsMsgProducer();

    /**
     * Used to push messages to other instances of TB Core Service
     *
     * @return
     */
    TbQueueProducer<TbProtoQueueMsg<ToCoreMsg>> getTbCoreMsgProducer();

    /**
     * Used to push messages to other instances of TB Core Service
     *
     * @return
     */
    TbQueueProducer<TbProtoQueueMsg<ToCoreNotificationMsg>> getTbCoreNotificationsMsgProducer();

    /**
     * Used to push messages to other instances of TB Core Service
     *
     * @return
     */
    TbQueueProducer<TbProtoQueueMsg<ToUsageStatsServiceMsg>> getTbUsageStatsMsgProducer();

    /**
     * Used to push messages to other instances of TB Core Service
     *
     * @return
     */
    TbQueueProducer<TbProtoQueueMsg<ToVersionControlServiceMsg>> getTbVersionControlMsgProducer();

    TbQueueProducer<TbProtoQueueMsg<ToHousekeeperServiceMsg>> getHousekeeperMsgProducer();

    TbQueueProducer<TbProtoQueueMsg<ToEdgeMsg>> getTbEdgeMsgProducer();

    TbQueueProducer<TbProtoQueueMsg<ToEdgeNotificationMsg>> getTbEdgeNotificationsMsgProducer();

    TbQueueProducer<TbProtoQueueMsg<ToEdgeEventNotificationMsg>> getTbEdgeEventsMsgProducer();

    TbQueueProducer<TbProtoQueueMsg<ToCalculatedFieldMsg>> getCalculatedFieldsMsgProducer();

    TbQueueProducer<TbProtoQueueMsg<ToCalculatedFieldNotificationMsg>> getCalculatedFieldsNotificationsMsgProducer();

}
