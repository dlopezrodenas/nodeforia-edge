// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.job;

import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.MoreExecutors;
import jakarta.annotation.Nullable;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.common.util.ThingsBoardExecutors;
import tech.nodeforia.rule.engine.api.JobManager;
import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.id.JobId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.job.Job;
import tech.nodeforia.server.common.data.job.JobResult;
import tech.nodeforia.server.common.data.job.JobStatus;
import tech.nodeforia.server.common.data.job.JobType;
import tech.nodeforia.server.common.data.job.task.Task;
import tech.nodeforia.server.common.data.job.task.TaskResult;
import tech.nodeforia.server.common.data.plugin.ComponentLifecycleEvent;
import tech.nodeforia.server.common.msg.plugin.ComponentLifecycleMsg;
import tech.nodeforia.server.common.msg.queue.ServiceType;
import tech.nodeforia.server.common.msg.queue.TbCallback;
import tech.nodeforia.server.common.msg.queue.TopicPartitionInfo;
import tech.nodeforia.server.dao.job.JobService;
import tech.nodeforia.server.gen.transport.TransportProtos.TaskProto;
import tech.nodeforia.server.queue.TbQueueCallback;
import tech.nodeforia.server.queue.TbQueueMsgMetadata;
import tech.nodeforia.server.queue.TbQueueProducer;
import tech.nodeforia.server.queue.common.TbProtoQueueMsg;
import tech.nodeforia.server.queue.discovery.PartitionService;
import tech.nodeforia.server.queue.settings.TasksQueueConfig;
import tech.nodeforia.server.queue.task.JobStatsService;
import tech.nodeforia.server.queue.task.TaskProducerQueueFactory;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Slf4j
public class DefaultJobManager implements JobManager {

    private final JobService jobService;
    private final JobStatsService jobStatsService;
    private final PartitionService partitionService;
    private final TasksQueueConfig queueConfig;
    private final Map<JobType, JobProcessor> jobProcessors;
    private final Map<JobType, TbQueueProducer<TbProtoQueueMsg<TaskProto>>> taskProducers;
    private final ExecutorService executor;
    private final ConcurrentHashMap<JobId, TbCallback> finishCallbacks = new ConcurrentHashMap<>();
    private final ScheduledExecutorService cleanupScheduler;

    public DefaultJobManager(JobService jobService, JobStatsService jobStatsService, PartitionService partitionService,
                             TaskProducerQueueFactory queueFactory, TasksQueueConfig queueConfig,
                             List<JobProcessor> jobProcessors) {
        this.jobService = jobService;
        this.jobStatsService = jobStatsService;
        this.partitionService = partitionService;
        this.queueConfig = queueConfig;
        this.jobProcessors = jobProcessors.stream().collect(Collectors.toMap(JobProcessor::getType, Function.identity()));
        this.taskProducers = Arrays.stream(JobType.values()).collect(Collectors.toMap(Function.identity(), queueFactory::createTaskProducer));
        this.executor = ThingsBoardExecutors.newWorkStealingPool(Math.max(4, Runtime.getRuntime().availableProcessors()), getClass());
        this.cleanupScheduler = ThingsBoardExecutors.newSingleThreadScheduledExecutor("job-callback-cleanup");
        this.cleanupScheduler.scheduleWithFixedDelay(this::cleanupStaleCallbacks, 1, 1, TimeUnit.HOURS);
    }

    @Override
    public ListenableFuture<Job> submitJob(Job job) {
        log.debug("Submitting job: {}", job);
        return Futures.submit(() -> jobService.saveJob(job.getTenantId(), job), executor);
    }

    @Override
    public ListenableFuture<Job> submitJob(Job job, TbCallback finishCallback) {
        ListenableFuture<Job> saveFuture = submitJob(job);
        if (finishCallback != null) {
            Futures.addCallback(saveFuture, new FutureCallback<>() {
                @Override
                public void onSuccess(Job savedJob) {
                    finishCallbacks.put(savedJob.getId(), finishCallback);
                }

                @Override
                public void onFailure(Throwable t) {
                    finishCallback.onFailure(t);
                }
            }, MoreExecutors.directExecutor());
        }
        return saveFuture;
    }

    @Override
    public void onJobUpdate(Job job) {
        JobStatus status = job.getStatus();
        switch (status) {
            case PENDING -> {
                executor.execute(() -> {
                    try {
                        processJob(job);
                    } catch (Throwable e) {
                        log.error("Failed to process job update: {}", job, e);
                    }
                });
            }
            case COMPLETED, FAILED -> {
                executor.execute(() -> {
                    try {
                        getJobProcessor(job.getType()).onJobFinished(job);
                    } catch (Throwable e) {
                        log.error("Failed to process job update: {}", job, e);
                    }
                });
            }
        }
    }

    @EventListener
    public void onJobUpdateEvent(ComponentLifecycleMsg event) {
        EntityId entityId = event.getEntityId();
        if (entityId.getEntityType() != EntityType.JOB) {
            return;
        }

        ComponentLifecycleEvent lifecycleEvent = event.getEvent();
        if (!lifecycleEvent.equals(ComponentLifecycleEvent.STOPPED) &&
            !lifecycleEvent.equals(ComponentLifecycleEvent.FAILED) &&
            !lifecycleEvent.equals(ComponentLifecycleEvent.UPDATED)) {
            return;
        }
        JobId jobId = new JobId(entityId.getId());
        TbCallback callback = finishCallbacks.remove(jobId);
        if (callback == null) {
            return;
        }
        executor.execute(() -> {
            try {
                Job job = jobService.findJobById(event.getTenantId(), jobId);
                invokeFinishCallback(job, callback);
            } catch (Throwable e) {
                log.error("[{}] Failed to invoke finish callback", jobId, e);
                callback.onFailure(e);
            }
        });
    }

    private void processJob(Job job) {
        TenantId tenantId = job.getTenantId();
        JobId jobId = job.getId();
        try {
            JobProcessor processor = getJobProcessor(job.getType());
            List<TaskResult> toReprocess = job.getConfiguration().getToReprocess();
            if (toReprocess == null) {
                int tasksCount = processor.process(job, this::submitTask);
                log.info("[{}][{}][{}] Submitted {} tasks", tenantId, jobId, job.getType(), tasksCount);
                jobStatsService.reportAllTasksSubmitted(tenantId, jobId, tasksCount);
            } else {
                processor.reprocess(job, toReprocess, this::submitTask);
                log.info("[{}][{}][{}] Submitted {} tasks for reprocessing", tenantId, jobId, job.getType(), toReprocess.size());
            }
        } catch (Throwable e) {
            log.error("[{}][{}][{}] Failed to submit tasks", tenantId, jobId, job.getType(), e);
            jobService.markAsFailed(tenantId, jobId, e.getMessage());
        }
    }

    @Override
    public void cancelJob(TenantId tenantId, JobId jobId) {
        log.info("[{}][{}] Cancelling job", tenantId, jobId);
        jobService.cancelJob(tenantId, jobId);
    }

    @Override
    public void reprocessJob(TenantId tenantId, JobId jobId) {
        log.info("[{}][{}] Reprocessing job", tenantId, jobId);
        Job job = jobService.findJobById(tenantId, jobId);
        if (job.getStatus() != JobStatus.FAILED) {
            throw new IllegalArgumentException("Job is not failed");
        }

        JobResult result = job.getResult();
        if (result.getGeneralError() != null) {
            job.presetResult();
        } else {
            List<TaskResult> taskFailures = result.getResults().stream()
                    .filter(taskResult -> !taskResult.isSuccess() && !taskResult.isDiscarded())
                    .toList();
            if (result.getFailedCount() > taskFailures.size()) {
                throw new IllegalArgumentException("Reprocessing not allowed since there are too many failures (more than " + taskFailures.size() + ")");
            }
            result.setFailedCount(0);
            result.setResults(result.getResults().stream()
                    .filter(TaskResult::isSuccess)
                    .toList());
            job.getConfiguration().setToReprocess(taskFailures);
        }
        job.getConfiguration().setTasksKey(UUID.randomUUID().toString());
        jobService.saveJob(tenantId, job);
    }

    private void submitTask(Task<?> task) {
        if (ObjectUtils.anyNull(task.getTenantId(), task.getJobId(), task.getKey())) {
            throw new IllegalArgumentException("Task " + task + " missing required fields");
        }

        log.debug("[{}][{}] Submitting task: {}", task.getTenantId(), task.getJobId(), task);
        TaskProto taskProto = TaskProto.newBuilder()
                .setValue(JacksonUtil.toString(task))
                .build();

        TbQueueProducer<TbProtoQueueMsg<TaskProto>> producer = taskProducers.get(task.getJobType());
        EntityId entityId = null;
        if (queueConfig.getPartitioningStrategy().equals("entity")) {
            entityId = task.getEntityId();
        }
        if (entityId == null) {
            entityId = task.getTenantId();
        }
        TopicPartitionInfo tpi = partitionService.resolve(ServiceType.TASK_PROCESSOR, task.getJobType().name(), task.getTenantId(), entityId);
        producer.send(tpi, new TbProtoQueueMsg<>(UUID.randomUUID(), taskProto), new TbQueueCallback() {
            @Override
            public void onSuccess(TbQueueMsgMetadata metadata) {
                log.trace("Submitted task to {}: {}", tpi, taskProto);
            }

            @Override
            public void onFailure(Throwable t) {
                log.warn("Failed to submit task: {}", task, t);
            }
        });
    }

    private void invokeFinishCallback(@Nullable Job job, TbCallback callback) {
        if (job == null) {
            callback.onFailure(new RuntimeException("Job not found"));
        } else if (job.getStatus() == JobStatus.COMPLETED) {
            callback.onSuccess();
        } else {
            callback.onFailure(new RuntimeException(job.getError()));
        }
    }

    private void cleanupStaleCallbacks() {
        finishCallbacks.entrySet().removeIf(entry -> {
            JobId jobId = entry.getKey();
            try {
                Job job = jobService.findJobById(TenantId.SYS_TENANT_ID, jobId);
                if (job == null || job.getStatus().isOneOf(JobStatus.COMPLETED, JobStatus.FAILED, JobStatus.CANCELLED)) {
                    invokeFinishCallback(job, entry.getValue());
                    return true;
                }
                return false;
            } catch (Throwable e) {
                log.error("[{}] Failed to cleanup stale callback", jobId, e);
                entry.getValue().onFailure(e);
                return true;
            }
        });
    }

    private JobProcessor getJobProcessor(JobType jobType) {
        return jobProcessors.get(jobType);
    }

    @PreDestroy
    private void destroy() {
        cleanupScheduler.shutdownNow();
        executor.shutdownNow();
    }

}
