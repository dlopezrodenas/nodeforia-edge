// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.queue.provider;

import tech.nodeforia.server.common.data.queue.Queue;
import tech.nodeforia.server.common.msg.queue.TopicPartitionInfo;
import tech.nodeforia.server.gen.js.JsInvokeProtos;
import tech.nodeforia.server.gen.transport.TransportProtos.CalculatedFieldStateProto;
import tech.nodeforia.server.gen.transport.TransportProtos.ToCalculatedFieldMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToCalculatedFieldNotificationMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToCoreMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToCoreNotificationMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToEdgeEventNotificationMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToEdgeMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToEdgeNotificationMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToOtaPackageStateServiceMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToRuleEngineMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToRuleEngineNotificationMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToTransportMsg;
import tech.nodeforia.server.queue.TbQueueAdmin;
import tech.nodeforia.server.queue.TbQueueConsumer;
import tech.nodeforia.server.queue.TbQueueProducer;
import tech.nodeforia.server.queue.TbQueueRequestTemplate;
import tech.nodeforia.server.queue.common.TbProtoJsQueueMsg;
import tech.nodeforia.server.queue.common.TbProtoQueueMsg;

/**
 * Responsible for initialization of various Producers and Consumers used by TB Core Node.
 * Implementation Depends on the queue queue.type from yml or TB_QUEUE_TYPE environment variable
 */
public interface TbRuleEngineQueueFactory extends TbUsageStatsClientQueueFactory, HousekeeperClientQueueFactory, EdqsClientQueueFactory {

    /**
     * Used to push messages to instances of TB Transport Service
     *
     * @return
     */
    TbQueueProducer<TbProtoQueueMsg<ToTransportMsg>> createTransportNotificationsMsgProducer();

    /**
     * Used to push messages to instances of TB RuleEngine Service
     *
     * @return
     */
    TbQueueProducer<TbProtoQueueMsg<ToRuleEngineMsg>> createRuleEngineMsgProducer();

    /**
     * Used to push notifications to instances of TB RuleEngine Service
     *
     * @return
     */
    TbQueueProducer<TbProtoQueueMsg<ToRuleEngineNotificationMsg>> createRuleEngineNotificationsMsgProducer();

    /**
     * Used to push messages to other instances of TB Core Service
     *
     * @return
     */
    TbQueueProducer<TbProtoQueueMsg<ToCoreMsg>> createTbCoreMsgProducer();

    /**
     * Used to push notifications to other instances of TB Core Service
     *
     * @return
     */
    TbQueueProducer<TbProtoQueueMsg<ToCoreNotificationMsg>> createTbCoreNotificationsMsgProducer();

    TbQueueProducer<TbProtoQueueMsg<ToEdgeMsg>> createEdgeMsgProducer();

    TbQueueProducer<TbProtoQueueMsg<ToEdgeNotificationMsg>> createEdgeNotificationsMsgProducer();

    default TbQueueProducer<TbProtoQueueMsg<ToEdgeEventNotificationMsg>> createEdgeEventMsgProducer() {
        return null;
    }

    /**
     * Used to consume messages about firmware update notifications to TB Core Service
     *
     * @return
     */
    TbQueueProducer<TbProtoQueueMsg<ToOtaPackageStateServiceMsg>> createToOtaPackageStateServiceMsgProducer();

    /**
     * Used to consume messages by TB Rule Engine Service
     *
     * @param configuration
     * @return
     */
    TbQueueConsumer<TbProtoQueueMsg<ToRuleEngineMsg>> createToRuleEngineMsgConsumer(Queue configuration);

    /**
     * Used to consume messages by TB Rule Engine Service
     * Intended usage for consumer per partition strategy
     *
     * @param configuration
     * @param partitionId   as a suffix for consumer name
     * @return TbQueueConsumer
     */
    default TbQueueConsumer<TbProtoQueueMsg<ToRuleEngineMsg>> createToRuleEngineMsgConsumer(Queue configuration, Integer partitionId) {
        return createToRuleEngineMsgConsumer(configuration);
    }

    /**
     * Used to consume high priority messages by TB Rule Engine Service
     *
     * @return
     */
    TbQueueConsumer<TbProtoQueueMsg<ToRuleEngineNotificationMsg>> createToRuleEngineNotificationsMsgConsumer();

    TbQueueRequestTemplate<TbProtoJsQueueMsg<JsInvokeProtos.RemoteJsRequest>, TbProtoQueueMsg<JsInvokeProtos.RemoteJsResponse>> createRemoteJsRequestTemplate();

    TbQueueConsumer<TbProtoQueueMsg<ToCalculatedFieldMsg>> createToCalculatedFieldMsgConsumer(TopicPartitionInfo tpi);

    TbQueueAdmin getCalculatedFieldQueueAdmin();

    TbQueueProducer<TbProtoQueueMsg<ToCalculatedFieldMsg>> createToCalculatedFieldMsgProducer();

    TbQueueConsumer<TbProtoQueueMsg<ToCalculatedFieldNotificationMsg>> createToCalculatedFieldNotificationMsgConsumer();

    TbQueueProducer<TbProtoQueueMsg<ToCalculatedFieldNotificationMsg>> createToCalculatedFieldNotificationMsgProducer();

    TbQueueConsumer<TbProtoQueueMsg<CalculatedFieldStateProto>> createCalculatedFieldStateConsumer();

    TbQueueProducer<TbProtoQueueMsg<CalculatedFieldStateProto>> createCalculatedFieldStateProducer();

}
