// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.queue.task;

import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;
import tech.nodeforia.server.common.data.job.JobType;
import tech.nodeforia.server.gen.transport.TransportProtos.TaskProto;
import tech.nodeforia.server.queue.TbQueueAdmin;
import tech.nodeforia.server.queue.TbQueueProducer;
import tech.nodeforia.server.queue.common.TbProtoQueueMsg;
import tech.nodeforia.server.queue.discovery.TbServiceInfoProvider;
import tech.nodeforia.server.queue.discovery.TopicService;
import tech.nodeforia.server.queue.kafka.TbKafkaAdmin;
import tech.nodeforia.server.queue.kafka.TbKafkaProducerTemplate;
import tech.nodeforia.server.queue.kafka.TbKafkaSettings;
import tech.nodeforia.server.queue.kafka.TbKafkaTopicConfigs;

@Component
@ConditionalOnExpression("'${queue.type:null}' == 'kafka' && ('${service.type:null}' == 'monolith' || " +
                         "'${service.type:null}' == 'tb-core' || '${service.type:null}' == 'tb-rule-engine')")
public class KafkaTaskProducerQueueFactory implements TaskProducerQueueFactory {

    private final TopicService topicService;
    private final TbServiceInfoProvider serviceInfoProvider;
    private final TbKafkaSettings kafkaSettings;
    private final TbQueueAdmin tasksAdmin;

    KafkaTaskProducerQueueFactory(TopicService topicService,
                                  TbServiceInfoProvider serviceInfoProvider,
                                  TbKafkaSettings kafkaSettings,
                                  TbKafkaTopicConfigs kafkaTopicConfigs) {
        this.topicService = topicService;
        this.kafkaSettings = kafkaSettings;
        this.serviceInfoProvider = serviceInfoProvider;
        this.tasksAdmin = new TbKafkaAdmin(kafkaSettings, kafkaTopicConfigs.getTasksConfigs());
    }

    @Override
    public TbQueueProducer<TbProtoQueueMsg<TaskProto>> createTaskProducer(JobType jobType) {
        return TbKafkaProducerTemplate.<TbProtoQueueMsg<TaskProto>>builder()
                .clientId(jobType.name().toLowerCase() + "-task-producer-" + serviceInfoProvider.getServiceId())
                .defaultTopic(topicService.buildTopicName(jobType.getTasksTopic()))
                .settings(kafkaSettings)
                .admin(tasksAdmin)
                .build();
    }

}
