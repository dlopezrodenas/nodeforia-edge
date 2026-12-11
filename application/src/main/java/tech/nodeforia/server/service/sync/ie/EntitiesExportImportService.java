// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.sync.ie;

import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.ExportableEntity;
import tech.nodeforia.server.common.data.exception.ThingsboardException;
import tech.nodeforia.server.common.data.id.EntityId;
import tech.nodeforia.server.common.data.sync.ie.EntityExportData;
import tech.nodeforia.server.common.data.sync.ie.EntityImportResult;
import tech.nodeforia.server.service.sync.vc.data.EntitiesExportCtx;
import tech.nodeforia.server.service.sync.vc.data.EntitiesImportCtx;

import java.util.Comparator;

public interface EntitiesExportImportService {

    <E extends ExportableEntity<I>, I extends EntityId> EntityExportData<E> exportEntity(EntitiesExportCtx<?> ctx, I entityId) throws ThingsboardException;

    <E extends ExportableEntity<I>, I extends EntityId> EntityImportResult<E> importEntity(EntitiesImportCtx ctx, EntityExportData<E> exportData) throws ThingsboardException;

    void saveReferencesAndRelations(EntitiesImportCtx ctx) throws ThingsboardException;

    Comparator<EntityType> getEntityTypeComparatorForImport();

}
