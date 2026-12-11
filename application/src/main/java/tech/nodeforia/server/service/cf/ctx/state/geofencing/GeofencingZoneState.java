// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.cf.ctx.state.geofencing;

import lombok.Data;
import lombok.EqualsAndHashCode;
import tech.nodeforia.common.util.JacksonUtil;
import tech.nodeforia.common.util.geo.Coordinates;
import tech.nodeforia.common.util.geo.PerimeterDefinition;
import tech.nodeforia.server.common.data.cf.configuration.geofencing.GeofencingPresenceStatus;
import tech.nodeforia.server.common.data.cf.configuration.geofencing.GeofencingTransitionEvent;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.kv.AttributeKvEntry;
import tech.nodeforia.server.common.data.kv.KvEntry;
import tech.nodeforia.server.common.util.ProtoUtils;
import tech.nodeforia.server.gen.transport.TransportProtos.GeofencingZoneProto;

import static tech.nodeforia.server.common.data.cf.configuration.geofencing.GeofencingPresenceStatus.INSIDE;
import static tech.nodeforia.server.common.data.cf.configuration.geofencing.GeofencingPresenceStatus.OUTSIDE;

@Data
public class GeofencingZoneState {

    private final EntityId zoneId;

    private long ts;
    private Long version;
    private PerimeterDefinition perimeterDefinition;

    @EqualsAndHashCode.Exclude
    private GeofencingPresenceStatus lastPresence;

    public GeofencingZoneState(EntityId zoneId, KvEntry entry) {
        this.zoneId = zoneId;
        if (!(entry instanceof AttributeKvEntry attributeKvEntry)) {
            throw new IllegalArgumentException("Invalid perimeter data source for zone with id: " + zoneId + ". Perimeter definition must be stored as attribute!");
        }
        this.ts = attributeKvEntry.getLastUpdateTs();
        this.version = attributeKvEntry.getVersion();
        if (entry.getValueAsString() == null) {
            throw new IllegalArgumentException("Perimeter attribute '" + entry.getKey() + "' not found for Zone with id: " + zoneId);
        }
        this.perimeterDefinition = JacksonUtil.fromString(entry.getValueAsString(), PerimeterDefinition.class,
                "Invalid perimeter definition format for Zone with id: " + zoneId + ". Failed to parse attribute '" + entry.getKey() + "'");
    }

    public GeofencingZoneState(GeofencingZoneProto proto) {
        this.zoneId = ProtoUtils.fromProto(proto.getZoneId());
        this.ts = proto.getTs();
        this.version = proto.getVersion();
        this.perimeterDefinition = JacksonUtil.fromString(proto.getPerimeterDefinition(), PerimeterDefinition.class);
        if (proto.hasInside()) {
            this.lastPresence = proto.getInside() ? INSIDE : OUTSIDE;
        }
    }

    public boolean update(GeofencingZoneState newZoneState) {
        if (newZoneState.getTs() <= this.ts) {
            return false;
        }
        Long newVersion = newZoneState.getVersion();
        if (newVersion == null || this.version == null || newVersion > this.version) {
            this.ts = newZoneState.getTs();
            this.version = newVersion;
            this.perimeterDefinition = newZoneState.getPerimeterDefinition();
            this.lastPresence = null;
            return true;
        }
        return false;
    }

    public GeofencingEvalResult evaluate(Coordinates entityCoordinates) {
        boolean nowInside = perimeterDefinition.checkMatches(entityCoordinates);

        GeofencingPresenceStatus status = nowInside ? INSIDE : OUTSIDE;

        // first evaluation
        if (this.lastPresence == null) {
            this.lastPresence = status;
            return new GeofencingEvalResult(null, status);
        }
        // State changed
        if (this.lastPresence != status) {
            this.lastPresence = status;
            GeofencingTransitionEvent transition = (status == GeofencingPresenceStatus.INSIDE) ?
                    GeofencingTransitionEvent.ENTERED : GeofencingTransitionEvent.LEFT;
            return new GeofencingEvalResult(transition, status);
        }
        // State unchanged
        return new GeofencingEvalResult(null, status);
    }

}
