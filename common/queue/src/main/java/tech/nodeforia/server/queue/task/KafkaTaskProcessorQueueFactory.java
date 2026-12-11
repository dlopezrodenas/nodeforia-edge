// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.queue.task;

import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;
import tech.nodeforia.server.common.data.job.JobType;
import tech.nodeforia.server.gen.transport.TransportProtos.JobStatsMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.TaskProto;
import tech.nodeforia.server.queue.TbQueueAdmin;
import tech.nodeforia.server.queue.TbQueueConsumer;
import tech.nodeforia.server.queue.TbQueueProducer;
import tech.nodeforia.server.queue.common.TbProtoQueueMsg;
import tech.nodeforia.server.queue.discovery.TbServiceInfoProvider;
import tech.nodeforia.server.queue.discovery.TopicService;
import tech.nodeforia.server.queue.kafka.TbKafkaAdmin;
import tech.nodeforia.server.queue.kafka.TbKafkaConsumerStatsService;
import tech.nodeforia.server.queue.kafka.TbKafkaConsumerTemplate;
import tech.nodeforia.server.queue.kafka.TbKafkaProducerTemplate;
import tech.nodeforia.server.queue.kafka.TbKafkaSettings;
import tech.nodeforia.server.queue.kafka.TbKafkaTopicConfigs;
import tech.nodeforia.server.queue.settings.TasksQueueConfig;

@Component
@ConditionalOnExpression("'${queue.type:null}'=='kafka'")
public class KafkaTaskProcessorQueueFactory implements TaskProcessorQueueFactory {

    private final TopicService topicService;
    private final TbServiceInfoProvider serviceInfoProvider;
    private final TasksQueueConfig tasksQueueConfig;
    private final TbKafkaSettings kafkaSettings;
    private final TbKafkaConsumerStatsService consumerStatsService;

    private final TbQueueAdmin tasksAdmin;

    public KafkaTaskProcessorQueueFactory(TopicService topicService,
                                          TbServiceInfoProvider serviceInfoProvider,
                                          TasksQueueConfig tasksQueueConfig,
                                          TbKafkaSettings kafkaSettings,
                                          TbKafkaConsumerStatsService consumerStatsService,
                                          TbKafkaTopicConfigs kafkaTopicConfigs) {
        this.topicService = topicService;
        this.serviceInfoProvider = serviceInfoProvider;
        this.tasksQueueConfig = tasksQueueConfig;
        this.kafkaSettings = kafkaSettings;
        this.consumerStatsService = consumerStatsService;
        this.tasksAdmin = new TbKafkaAdmin(kafkaSettings, kafkaTopicConfigs.getTasksConfigs());
    }

    @Override
    public TbQueueConsumer<TbProtoQueueMsg<TaskProto>> createTaskConsumer(JobType jobType) {
        return TbKafkaConsumerTemplate.<TbProtoQueueMsg<TaskProto>>builder()
                .settings(kafkaSettings)
                .topic(topicService.buildTopicName(jobType.getTasksTopic()))
                .clientId(jobType.name().toLowerCase() + "-task-consumer-" + serviceInfoProvider.getServiceId())
                .groupId(topicService.buildTopicName(jobType.name().toLowerCase() + "-task-consumer-group"))
                .decoder(msg -> new TbProtoQueueMsg<>(msg.getKey(), TaskProto.parseFrom(msg.getData()), msg.getHeaders()))
                .admin(tasksAdmin)
                .statsService(consumerStatsService)
                .build();
    }

    @Override
    public TbQueueProducer<TbProtoQueueMsg<JobStatsMsg>> createJobStatsProducer() {
        return TbKafkaProducerTemplate.<TbProtoQueueMsg<JobStatsMsg>>builder()
                .clientId("job-stats-producer-" + serviceInfoProvider.getServiceId())
                .defaultTopic(topicService.buildTopicName(tasksQueueConfig.getStatsTopic()))
                .settings(kafkaSettings)
                .admin(tasksAdmin)
                .build();
    }

}
