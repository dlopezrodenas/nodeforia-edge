// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.entitiy.tenant.profile;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tech.nodeforia.server.common.data.TenantProfile;
import tech.nodeforia.server.common.data.audit.ActionType;
import tech.nodeforia.server.common.data.exception.ThingsboardErrorCode;
import tech.nodeforia.server.common.data.exception.ThingsboardException;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.dao.tenant.TbTenantProfileCache;
import tech.nodeforia.server.dao.tenant.TenantProfileService;
import tech.nodeforia.server.dao.tenant.TenantService;
import tech.nodeforia.server.exception.DataValidationException;
import tech.nodeforia.server.queue.util.TbCoreComponent;
import tech.nodeforia.server.service.entitiy.AbstractTbEntityService;
import tech.nodeforia.server.service.entitiy.queue.TbQueueService;

import java.util.List;

import static tech.nodeforia.server.common.data.EntityType.TENANT_PROFILE;

@Slf4j
@Service
@TbCoreComponent
@AllArgsConstructor
public class DefaultTbTenantProfileService extends AbstractTbEntityService implements TbTenantProfileService {
    private final TbQueueService tbQueueService;
    private final TenantProfileService tenantProfileService;
    private final TenantService tenantService;
    private final TbTenantProfileCache tenantProfileCache;

    @Override
    public TenantProfile
    save(TenantId tenantId, TenantProfile tenantProfile, TenantProfile oldTenantProfile, User user) throws ThingsboardException {
        ActionType actionType = tenantProfile.getId() == null ? ActionType.ADDED : ActionType.UPDATED;
        try {
            TenantProfile savedTenantProfile = checkNotNull(tenantProfileService.saveTenantProfile(tenantId, tenantProfile));
            tenantProfileCache.put(savedTenantProfile);
            logEntityActionService.logEntityAction(tenantId, savedTenantProfile.getId(), savedTenantProfile, null,
                    actionType, user);

            List<TenantId> tenantIds = tenantService.findTenantIdsByTenantProfileId(savedTenantProfile.getId());
            tbQueueService.updateQueuesByTenants(tenantIds, savedTenantProfile, oldTenantProfile);

            return savedTenantProfile;
        } catch (ThingsboardException e) {
            log.debug("Failed to save tenant profile because ThingsboardException [{}]", tenantProfile, e);
            logEntityActionService.logEntityAction(tenantId, getOrEmptyId(tenantProfile.getId(), TENANT_PROFILE), tenantProfile, actionType, user, e);
            throw e;
        } catch (DataValidationException e) {
            log.debug("Failed to save tenant profile because data validation [{}]", tenantProfile, e);
            logEntityActionService.logEntityAction(tenantId, getOrEmptyId(tenantProfile.getId(), TENANT_PROFILE), tenantProfile, actionType, user, e);
            throw new ThingsboardException(e.getMessage(), e, ThingsboardErrorCode.BAD_REQUEST_PARAMS);
        } catch (Exception e) {
            log.debug("Failed to save tenant profile because Exception [{}]", tenantProfile, e);
            logEntityActionService.logEntityAction(tenantId, getOrEmptyId(tenantProfile.getId(), TENANT_PROFILE), tenantProfile, actionType, user, e);
            throw new ThingsboardException(e.getMessage(), e, ThingsboardErrorCode.GENERAL);
        }

    }

    @Override
    public void delete(TenantId tenantId, @NotNull TenantProfile tenantProfile, User user) throws ThingsboardException {
        ActionType actionType = ActionType.DELETED;
        try {
            tenantProfileService.deleteTenantProfile(tenantId, tenantProfile.getId());
            logEntityActionService.logEntityAction(tenantId, tenantProfile.getId(), tenantProfile, null, actionType, user);
        } catch (Exception e) {
            logEntityActionService.logEntityAction(tenantId, tenantProfile.getId(), tenantProfile, null, actionType, user, e);
            throw e;
        }
    }

    @Override
    public TenantProfile setDefaultTenantProfile(TenantId tenantId, @NotNull TenantProfile tenantProfile, User user) throws ThingsboardException {
        ActionType actionType = ActionType.UPDATED;
        try {
            TenantProfile savedTenantProfile = tenantProfileService.setDefaultTenantProfile(tenantId, tenantProfile.getId());
            logEntityActionService.logEntityAction(tenantId, tenantProfile.getId(), savedTenantProfile, null, actionType, user);
            return savedTenantProfile;
        } catch (DataValidationException e) {
            log.debug("Failed to set default tenant profile due to data validation [{}]", tenantProfile, e);
            logEntityActionService.logEntityAction(tenantId, tenantProfile.getId(), tenantProfile, actionType, user, e);
            throw new ThingsboardException(e.getMessage(), e, ThingsboardErrorCode.BAD_REQUEST_PARAMS);
        } catch (Exception e) {
            log.debug("Failed to set default tenant profile [{}]", tenantProfile, e);
            logEntityActionService.logEntityAction(tenantId, tenantProfile.getId(), tenantProfile, actionType, user, e);
            throw new ThingsboardException(e.getMessage(), e, ThingsboardErrorCode.GENERAL);
        }
    }
}
