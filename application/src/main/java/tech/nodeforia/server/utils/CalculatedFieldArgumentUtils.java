// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.utils;

import lombok.NonNull;
import org.apache.commons.lang3.math.NumberUtils;
import tech.nodeforia.server.common.data.StringUtils;
import tech.nodeforia.server.common.data.cf.configuration.Argument;
import tech.nodeforia.server.common.data.cf.configuration.aggregation.AggMetric;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.kv.AttributeKvEntry;
import tech.nodeforia.server.common.data.kv.BaseAttributeKvEntry;
import tech.nodeforia.server.common.data.kv.BasicTsKvEntry;
import tech.nodeforia.server.common.data.kv.BooleanDataEntry;
import tech.nodeforia.server.common.data.kv.DoubleDataEntry;
import tech.nodeforia.server.common.data.kv.KvEntry;
import tech.nodeforia.server.common.data.kv.StringDataEntry;
import tech.nodeforia.server.common.data.kv.TsKvEntry;
import tech.nodeforia.server.service.cf.ctx.state.ArgumentEntry;
import tech.nodeforia.server.service.cf.ctx.state.CalculatedFieldCtx;
import tech.nodeforia.server.service.cf.ctx.state.CalculatedFieldState;
import tech.nodeforia.server.service.cf.ctx.state.ScriptCalculatedFieldState;
import tech.nodeforia.server.service.cf.ctx.state.SimpleCalculatedFieldState;
import tech.nodeforia.server.service.cf.ctx.state.SingleValueArgumentEntry;
import tech.nodeforia.server.service.cf.ctx.state.aggregation.RelatedEntitiesAggregationCalculatedFieldState;
import tech.nodeforia.server.service.cf.ctx.state.aggregation.single.AggIntervalEntry;
import tech.nodeforia.server.service.cf.ctx.state.aggregation.single.AggIntervalEntryStatus;
import tech.nodeforia.server.service.cf.ctx.state.aggregation.single.EntityAggregationArgumentEntry;
import tech.nodeforia.server.service.cf.ctx.state.aggregation.single.EntityAggregationCalculatedFieldState;
import tech.nodeforia.server.service.cf.ctx.state.alarm.AlarmCalculatedFieldState;
import tech.nodeforia.server.service.cf.ctx.state.geofencing.GeofencingCalculatedFieldState;
import tech.nodeforia.server.service.cf.ctx.state.propagation.PropagationCalculatedFieldState;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static tech.nodeforia.server.service.cf.ctx.state.SingleValueArgumentEntry.DEFAULT_VERSION;

public class CalculatedFieldArgumentUtils {

    public static ArgumentEntry transformSingleValueArgument(@NonNull KvEntry kvEntry) {
        return kvEntry.getValue() != null ? ArgumentEntry.createSingleValueArgument(kvEntry) : new SingleValueArgumentEntry();
    }

    public static ArgumentEntry transformTsRollingArgument(List<TsKvEntry> tsRolling, int limit, long argTimeWindow) {
        return ArgumentEntry.createTsRollingArgument(tsRolling, limit, argTimeWindow);
    }

    public static ArgumentEntry transformAggMetricArgument(List<TsKvEntry> timeSeries, String argKey, AggMetric aggMetric) {
        if (timeSeries == null || timeSeries.isEmpty()) {
            return createDefaultMetricArgumentEntry(argKey, aggMetric);
        }
        return ArgumentEntry.createSingleValueArgument(timeSeries.get(0));
    }

    public static ArgumentEntry createDefaultMetricArgumentEntry(String argKey, AggMetric metric) {
        Double defaultValue = metric.getDefaultValue();
        if (defaultValue != null) {
            return ArgumentEntry.createSingleValueArgument(new DoubleDataEntry(argKey, defaultValue));
        }
        return new SingleValueArgumentEntry();
    }

    public static ArgumentEntry transformAggregationArgument(List<TsKvEntry> timeSeries, long startIntervalTs, long endIntervalTs) {
        Map<AggIntervalEntry, AggIntervalEntryStatus> aggIntervals = new HashMap<>();
        AggIntervalEntry aggIntervalEntry = new AggIntervalEntry(startIntervalTs, endIntervalTs);
        if (timeSeries == null || timeSeries.isEmpty()) {
            aggIntervals.put(aggIntervalEntry, new AggIntervalEntryStatus());
        } else {
            aggIntervals.put(aggIntervalEntry, new AggIntervalEntryStatus(System.currentTimeMillis()));
        }
        return new EntityAggregationArgumentEntry(aggIntervals);
    }

    private static KvEntry createDefaultKvEntry(Argument argument) {
        String key = argument.getRefEntityKey().getKey();
        String defaultValue = argument.getDefaultValue();
        if (StringUtils.isBlank(defaultValue)) {
            return new StringDataEntry(key, null);
        }
        if (NumberUtils.isParsable(defaultValue)) {
            return new DoubleDataEntry(key, Double.parseDouble(defaultValue));
        }
        if ("true".equalsIgnoreCase(defaultValue) || "false".equalsIgnoreCase(defaultValue)) {
            return new BooleanDataEntry(key, Boolean.parseBoolean(defaultValue));
        }
        return new StringDataEntry(key, defaultValue);
    }

    public static TsKvEntry createDefaultTsKvEntry(Argument argument, long ts) {
        return new BasicTsKvEntry(ts, createDefaultKvEntry(argument), DEFAULT_VERSION);
    }
    public static AttributeKvEntry createDefaultAttributeEntry(Argument argument, long ts) {
        return new BaseAttributeKvEntry(createDefaultKvEntry(argument), ts, DEFAULT_VERSION);
    }

    public static CalculatedFieldState createStateByType(CalculatedFieldCtx ctx, EntityId entityId) {
        return switch (ctx.getCfType()) {
            case SIMPLE -> new SimpleCalculatedFieldState(entityId);
            case SCRIPT -> new ScriptCalculatedFieldState(entityId);
            case GEOFENCING -> new GeofencingCalculatedFieldState(entityId);
            case ALARM -> new AlarmCalculatedFieldState(entityId);
            case PROPAGATION -> new PropagationCalculatedFieldState(entityId);
            case RELATED_ENTITIES_AGGREGATION -> new RelatedEntitiesAggregationCalculatedFieldState(entityId);
            case ENTITY_AGGREGATION -> new EntityAggregationCalculatedFieldState(entityId);
        };
    }

}
