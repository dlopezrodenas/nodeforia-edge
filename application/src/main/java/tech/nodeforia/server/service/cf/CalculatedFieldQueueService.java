// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.cf;

import com.google.common.util.concurrent.FutureCallback;
import tech.nodeforia.rule.engine.api.AttributesDeleteRequest;
import tech.nodeforia.rule.engine.api.AttributesSaveRequest;
import tech.nodeforia.rule.engine.api.RuleEngineCalculatedFieldQueueService;
import tech.nodeforia.rule.engine.api.TimeseriesDeleteRequest;
import tech.nodeforia.rule.engine.api.TimeseriesSaveRequest;
import tech.nodeforia.server.common.data.kv.AttributesSaveResult;
import tech.nodeforia.server.common.data.kv.TimeseriesSaveResult;

import java.util.List;

public interface CalculatedFieldQueueService extends RuleEngineCalculatedFieldQueueService {

    /**
     * Filter CFs based on the request entity. Push to the queue if any matching CF exist;
     *
     * @param request - telemetry save request;
     * @param callback
     */
    void pushRequestToQueue(TimeseriesSaveRequest request, TimeseriesSaveResult result, FutureCallback<Void> callback);

    void pushRequestToQueue(AttributesSaveRequest request, AttributesSaveResult result, FutureCallback<Void> callback);

    void pushRequestToQueue(AttributesDeleteRequest request, List<String> result, FutureCallback<Void> callback);

    void pushRequestToQueue(TimeseriesDeleteRequest request, List<String> result, FutureCallback<Void> callback);

}
