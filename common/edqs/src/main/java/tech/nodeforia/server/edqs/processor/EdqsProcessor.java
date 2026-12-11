// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.edqs.processor;

import com.google.common.collect.Sets;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListeningExecutorService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import tech.nodeforia.common.util.ExceptionUtil;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.common.util.ThingsBoardThreadFactory;
import tech.nodeforia.server.common.data.ObjectType;
import tech.nodeforia.server.common.data.edqs.EdqsEvent;
import tech.nodeforia.server.common.data.edqs.EdqsEventType;
import tech.nodeforia.server.common.data.edqs.EdqsObject;
import tech.nodeforia.server.common.data.edqs.query.EdqsRequest;
import tech.nodeforia.server.common.data.edqs.query.EdqsResponse;
import tech.nodeforia.server.common.data.edqs.query.QueryResult;
import tech.nodeforia.server.common.data.id.CustomerId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.util.CollectionsUtil;
import tech.nodeforia.server.common.msg.queue.ServiceType;
import tech.nodeforia.server.common.msg.queue.TopicPartitionInfo;
import tech.nodeforia.server.edqs.repo.EdqsRepository;
import tech.nodeforia.server.edqs.state.EdqsPartitionService;
import tech.nodeforia.server.edqs.state.EdqsStateService;
import tech.nodeforia.server.edqs.util.EdqsMapper;
import tech.nodeforia.server.edqs.util.VersionsStore;
import tech.nodeforia.server.gen.transport.TransportProtos;
import tech.nodeforia.server.gen.transport.TransportProtos.EdqsEventMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.FromEdqsMsg;
import tech.nodeforia.server.gen.transport.TransportProtos.ToEdqsMsg;
import tech.nodeforia.server.queue.TbQueueHandler;
import tech.nodeforia.server.queue.common.PartitionedQueueResponseTemplate;
import tech.nodeforia.server.queue.common.TbProtoQueueMsg;
import tech.nodeforia.server.queue.common.consumer.PartitionedQueueConsumerManager;
import tech.nodeforia.server.queue.discovery.DiscoveryService;
import tech.nodeforia.server.queue.discovery.QueueKey;
import tech.nodeforia.server.queue.discovery.TopicService;
import tech.nodeforia.server.queue.discovery.event.PartitionChangeEvent;
import tech.nodeforia.server.queue.edqs.EdqsComponent;
import tech.nodeforia.server.queue.edqs.EdqsConfig;
import tech.nodeforia.server.queue.edqs.EdqsConfig.EdqsPartitioningStrategy;
import tech.nodeforia.server.queue.edqs.EdqsExecutors;
import tech.nodeforia.server.queue.edqs.EdqsQueueFactory;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static tech.nodeforia.server.common.msg.queue.TopicPartitionInfo.withTopic;

@EdqsComponent
@Service
@RequiredArgsConstructor
@Slf4j
public class EdqsProcessor implements TbQueueHandler<TbProtoQueueMsg<ToEdqsMsg>, TbProtoQueueMsg<FromEdqsMsg>> {

    private final EdqsQueueFactory queueFactory;
    private final EdqsMapper mapper;
    private final EdqsRepository repository;
    private final EdqsConfig config;
    private final EdqsExecutors edqsExecutors;
    private final EdqsPartitionService partitionService;
    private final DiscoveryService discoveryService;
    private final TopicService topicService;
    private final ConfigurableApplicationContext applicationContext;
    private final EdqsStateService stateService;

    private PartitionedQueueConsumerManager<TbProtoQueueMsg<ToEdqsMsg>> eventConsumer;
    private PartitionedQueueResponseTemplate<TbProtoQueueMsg<ToEdqsMsg>, TbProtoQueueMsg<FromEdqsMsg>> responseTemplate;
    private ListeningExecutorService requestExecutor;
    private VersionsStore versionsStore;
    private final AtomicInteger counter = new AtomicInteger();

    @Getter
    private Consumer<Throwable> errorHandler;

    @PostConstruct
    private void init() {
        errorHandler = error -> {
            if (error instanceof OutOfMemoryError) {
                log.error("OOM detected, shutting down");
                repository.clear();
                discoveryService.setReady(false);
                Executors.newSingleThreadExecutor(ThingsBoardThreadFactory.forName("edqs-shutdown"))
                        .execute(applicationContext::close);
            }
        };
        requestExecutor = edqsExecutors.getRequestExecutor();
        versionsStore = new VersionsStore(config.getVersionsCacheTtl());

        eventConsumer = PartitionedQueueConsumerManager.<TbProtoQueueMsg<ToEdqsMsg>>create()
                .queueKey(new QueueKey(ServiceType.EDQS, config.getEventsTopic()))
                .topic(topicService.buildTopicName(config.getEventsTopic()))
                .pollInterval(config.getPollInterval())
                .msgPackProcessor((msgs, consumer, consumerKey, config) -> {
                    for (TbProtoQueueMsg<ToEdqsMsg> queueMsg : msgs) {
                        if (consumer.isStopped()) {
                            return;
                        }
                        try {
                            ToEdqsMsg msg = queueMsg.getValue();
                            process(msg, true);
                        } catch (Exception t) {
                            log.error("Failed to process message: {}", queueMsg, t);
                        }
                    }
                    consumer.commit();
                })
                .consumerCreator((config, tpi) -> queueFactory.createEdqsEventsConsumer())
                .queueAdmin(queueFactory.getEdqsQueueAdmin())
                .consumerExecutor(edqsExecutors.getConsumersExecutor())
                .taskExecutor(edqsExecutors.getConsumerTaskExecutor())
                .scheduler(edqsExecutors.getScheduler())
                .uncaughtErrorHandler(errorHandler)
                .build();
        responseTemplate = queueFactory.createEdqsResponseTemplate(this);

        stateService.init(eventConsumer, List.of(responseTemplate.getRequestConsumer()));
    }

    @EventListener
    public void onPartitionsChange(PartitionChangeEvent event) {
        if (event.getServiceType() != ServiceType.EDQS) {
            return;
        }
        try {
            Set<TopicPartitionInfo> newPartitions = event.getNewPartitions().get(new QueueKey(ServiceType.EDQS));
            stateService.process(withTopic(newPartitions, topicService.buildTopicName(config.getStateTopic())));
            // partitions for event and request consumers are updated by stateService

            Set<TopicPartitionInfo> oldPartitions = event.getOldPartitions().get(new QueueKey(ServiceType.EDQS));
            if (CollectionsUtil.isNotEmpty(oldPartitions)) {
                Set<Integer> removedPartitions = Sets.difference(oldPartitions, newPartitions).stream()
                        .map(tpi -> tpi.getPartition().orElse(-1)).collect(Collectors.toSet());
                if (removedPartitions.isEmpty()) {
                    return;
                }

                if (config.getPartitioningStrategy() == EdqsPartitioningStrategy.TENANT) {
                    repository.clearIf(tenantId -> {
                        Integer partition = partitionService.resolvePartition(tenantId, null);
                        return removedPartitions.contains(partition);
                    });
                } else {
                    log.warn("Partitions {} were removed but shouldn't be (due to NONE partitioning strategy)", removedPartitions);
                }
            }
        } catch (Throwable t) {
            log.error("Failed to handle partition change event {}", event, t);
        }
    }

    @Override
    public ListenableFuture<TbProtoQueueMsg<FromEdqsMsg>> handle(TbProtoQueueMsg<ToEdqsMsg> queueMsg) {
        ToEdqsMsg toEdqsMsg = queueMsg.getValue();
        return requestExecutor.submit(() -> {
            EdqsRequest request;
            TenantId tenantId;
            CustomerId customerId;
            try {
                request = Objects.requireNonNull(JacksonUtil.fromString(toEdqsMsg.getRequestMsg().getValue(), EdqsRequest.class));
                tenantId = getTenantId(toEdqsMsg);
                customerId = getCustomerId(toEdqsMsg);
            } catch (Exception e) {
                log.error("Failed to parse request msg: {}", toEdqsMsg, e);
                throw e;
            }

            EdqsResponse response = processRequest(tenantId, customerId, request);
            return new TbProtoQueueMsg<>(queueMsg.getKey(), FromEdqsMsg.newBuilder()
                    .setResponseMsg(TransportProtos.EdqsResponseMsg.newBuilder()
                            .setValue(JacksonUtil.toString(response))
                            .build())
                    .build(), queueMsg.getHeaders());
        });
    }

    @Override
    public TbProtoQueueMsg<FromEdqsMsg> constructErrorResponseMsg(TbProtoQueueMsg<ToEdqsMsg> request, Throwable e) {
        EdqsResponse response = new EdqsResponse();
        String errorMessage;
        if (e instanceof org.apache.kafka.common.errors.RecordTooLargeException) {
            errorMessage = "Result set is too large";
        } else if (e instanceof IllegalArgumentException || e instanceof NullPointerException) {
            errorMessage = "Invalid request format or missing data: " + ExceptionUtil.getMessage(e);
        } else {
            errorMessage = ExceptionUtil.getMessage(e);
        }
        response.setError(errorMessage);
        return new TbProtoQueueMsg<>(request.getKey(), FromEdqsMsg.newBuilder()
                .setResponseMsg(TransportProtos.EdqsResponseMsg.newBuilder()
                        .setValue(JacksonUtil.toString(response))
                        .build())
                .build(), request.getHeaders());
    }

    private EdqsResponse processRequest(TenantId tenantId, CustomerId customerId, EdqsRequest request) {
        EdqsResponse response = new EdqsResponse();
        try {
            if (request.getEntityDataQuery() != null) {
                PageData<QueryResult> result = repository.findEntityDataByQuery(tenantId, customerId,
                        request.getEntityDataQuery(), false);
                response.setEntityDataQueryResult(result.mapData(QueryResult::toOldEntityData));
            } else if (request.getEntityCountQuery() != null) {
                long result = repository.countEntitiesByQuery(tenantId, customerId, request.getEntityCountQuery(), tenantId.isSysTenantId());
                response.setEntityCountQueryResult(result);
            }
            log.trace("[{}] Request: {}, response: {}", tenantId, request, response);
        } catch (Throwable e) {
            log.error("[{}] Failed to process request: {}", tenantId, request, e);
            response.setError(ExceptionUtil.getMessage(e));
        }
        return response;
    }

    public void process(ToEdqsMsg edqsMsg, boolean backup) {
        log.trace("Processing message: {}", edqsMsg);
        if (edqsMsg.hasEventMsg()) {
            EdqsEventMsg eventMsg = edqsMsg.getEventMsg();
            TenantId tenantId = getTenantId(edqsMsg);
            ObjectType objectType = ObjectType.valueOf(eventMsg.getObjectType());
            EdqsEventType eventType = EdqsEventType.valueOf(eventMsg.getEventType());
            Long version = eventMsg.hasVersion() ? eventMsg.getVersion() : null;
            EdqsObject object = mapper.deserialize(objectType, eventMsg.getData().toByteArray(), false);

            if (version != null) {
                if (!versionsStore.isNew(mapper.getKey(object), version)) {
                    return;
                }
            } else if (!ObjectType.unversionedTypes.contains(objectType)) {
                log.warn("[{}] {} doesn't have version: {}", tenantId, objectType, object);
            }
            if (backup) {
                stateService.save(tenantId, objectType, object.stringKey(), eventType, edqsMsg);
            }

            int count = counter.incrementAndGet();
            if (count % 100000 == 0) {
                log.info("Processed {} events", count);
            }

            EdqsEvent event = EdqsEvent.builder()
                    .tenantId(tenantId)
                    .objectType(objectType)
                    .eventType(eventType)
                    .object(object)
                    .build();
            log.debug("Processing event: {}", event);
            repository.processEvent(event);
        }
    }

    private TenantId getTenantId(ToEdqsMsg edqsMsg) {
        return TenantId.fromUUID(new UUID(edqsMsg.getTenantIdMSB(), edqsMsg.getTenantIdLSB()));
    }

    private CustomerId getCustomerId(ToEdqsMsg edqsMsg) {
        if (edqsMsg.getCustomerIdMSB() != 0 && edqsMsg.getCustomerIdLSB() != 0) {
            return new CustomerId(new UUID(edqsMsg.getCustomerIdMSB(), edqsMsg.getCustomerIdLSB()));
        } else {
            return null;
        }
    }

    @PreDestroy
    public void destroy() throws InterruptedException {
        eventConsumer.stop();
        eventConsumer.awaitStop();
        responseTemplate.stop();
        stateService.stop();
        versionsStore.shutdown();
    }

}
