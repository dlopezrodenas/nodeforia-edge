// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.service.resource;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tech.nodeforia.server.common.data.Dashboard;
import tech.nodeforia.server.common.data.EntityType;
import tech.nodeforia.server.common.data.ResourceExportData;
import tech.nodeforia.server.common.data.ResourceType;
import tech.nodeforia.server.common.data.TbResource;
import tech.nodeforia.server.common.data.TbResourceDeleteResult;
import tech.nodeforia.server.common.data.TbResourceInfo;
import tech.nodeforia.server.common.data.User;
import tech.nodeforia.server.common.data.audit.ActionType;
import tech.nodeforia.server.common.data.exception.ThingsboardException;
import tech.nodeforia.server.common.data.id.TbResourceId;
import tech.nodeforia.server.common.data.id.TenantId;
import tech.nodeforia.server.common.data.lwm2m.LwM2mObject;
import tech.nodeforia.server.common.data.page.PageData;
import tech.nodeforia.server.common.data.page.PageLink;
import tech.nodeforia.server.common.data.widget.WidgetTypeDetails;
import tech.nodeforia.server.dao.resource.ImageService;
import tech.nodeforia.server.dao.resource.ResourceService;
import tech.nodeforia.server.queue.util.TbCoreComponent;
import tech.nodeforia.server.service.entitiy.AbstractTbEntityService;
import tech.nodeforia.server.service.security.model.SecurityUser;
import tech.nodeforia.server.service.security.permission.AccessControlService;
import tech.nodeforia.server.service.security.permission.Operation;
import tech.nodeforia.server.service.security.permission.Resource;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static tech.nodeforia.server.dao.device.DeviceServiceImpl.INCORRECT_TENANT_ID;
import static tech.nodeforia.server.dao.service.Validator.validateId;
import static tech.nodeforia.server.utils.LwM2mObjectModelUtils.toLwM2mObject;
import static tech.nodeforia.server.utils.LwM2mObjectModelUtils.toLwm2mResource;

@Slf4j
@Service
@TbCoreComponent
@RequiredArgsConstructor
public class DefaultTbResourceService extends AbstractTbEntityService implements TbResourceService {

    private final ResourceService resourceService;
    private final ImageService imageService;
    private final TbImageService tbImageService;
    private final AccessControlService accessControlService;

    @Override
    public TbResourceInfo save(TbResource resource, SecurityUser user) throws ThingsboardException {
        if (resource.getResourceType() == ResourceType.IMAGE) {
            throw new IllegalArgumentException("Image resource type is not supported");
        }
        ActionType actionType = resource.getId() == null ? ActionType.ADDED : ActionType.UPDATED;
        TenantId tenantId = resource.getTenantId();
        try {
            if (ResourceType.LWM2M_MODEL.equals(resource.getResourceType()) && resource.getId() == null) {
                toLwm2mResource(resource);
            } else if (resource.getResourceKey() == null) {
                resource.setResourceKey(resource.getFileName());
            }
            TbResourceInfo savedResource = new TbResourceInfo(resourceService.saveResource(resource));
            logEntityActionService.logEntityAction(tenantId, savedResource.getId(), savedResource, actionType, user);
            return savedResource;
        } catch (Exception e) {
            logEntityActionService.logEntityAction(tenantId, emptyId(EntityType.TB_RESOURCE), new TbResourceInfo(resource), actionType, user, e);
            throw e;
        }
    }

    @Override
    public TbResourceDeleteResult delete(TbResourceInfo tbResource, boolean force, User user) {
        if (tbResource.getResourceType() == ResourceType.IMAGE) {
            throw new IllegalArgumentException("Image resource type is not supported");
        }
        ActionType actionType = ActionType.DELETED;
        TbResourceId resourceId = tbResource.getId();
        TenantId tenantId = tbResource.getTenantId();
        try {
            TbResourceDeleteResult result = resourceService.deleteResource(tenantId, resourceId, force);
            if (result.isSuccess()) {
                logEntityActionService.logEntityAction(tenantId, resourceId, tbResource, actionType, user, resourceId.toString());
            }
            return result;
        } catch (Exception e) {
            logEntityActionService.logEntityAction(tenantId, emptyId(EntityType.TB_RESOURCE),
                    actionType, user, e, resourceId.toString());
            throw e;
        }
    }

    @Override
    public List<LwM2mObject> findLwM2mObject(TenantId tenantId, String sortOrder, String sortProperty, String[] objectIds) {
        log.trace("Executing findByTenantId [{}]", tenantId);
        validateId(tenantId, id -> INCORRECT_TENANT_ID + id);
        List<TbResource> resources = resourceService.findTenantResourcesByResourceTypeAndObjectIds(tenantId, ResourceType.LWM2M_MODEL,
                objectIds);
        return resources.stream()
                .flatMap(s -> Stream.ofNullable(toLwM2mObject(s, false)))
                .sorted(getComparator(sortProperty, sortOrder))
                .collect(Collectors.toList());
    }

    @Override
    public List<LwM2mObject> findLwM2mObjectPage(TenantId tenantId, String sortProperty, String sortOrder, PageLink pageLink) {
        log.trace("Executing findByTenantId [{}]", tenantId);
        validateId(tenantId, id -> INCORRECT_TENANT_ID + id);
        PageData<TbResource> resourcePageData = resourceService.findTenantResourcesByResourceTypeAndPageLink(tenantId, ResourceType.LWM2M_MODEL, pageLink);
        return resourcePageData.getData().stream()
                .flatMap(s -> Stream.ofNullable(toLwM2mObject(s, false)))
                .sorted(getComparator(sortProperty, sortOrder))
                .collect(Collectors.toList());
    }

    @Override
    public List<ResourceExportData> exportResources(Dashboard dashboard, SecurityUser user) throws ThingsboardException {
        return exportResources(() -> imageService.getUsedImages(dashboard), () -> resourceService.getUsedResources(user.getTenantId(), dashboard), user);
    }

    @Override
    public List<ResourceExportData> exportResources(WidgetTypeDetails widgetTypeDetails, SecurityUser user) throws ThingsboardException {
        return exportResources(() -> imageService.getUsedImages(widgetTypeDetails), () -> resourceService.getUsedResources(user.getTenantId(), widgetTypeDetails), user);
    }

    @Override
    public void importResources(List<ResourceExportData> resources, SecurityUser user) throws Exception {
        for (ResourceExportData resourceData : resources) {
            TbResourceInfo resourceInfo;
            if (resourceData.getType() == ResourceType.IMAGE) {
                resourceInfo = tbImageService.importImage(resourceData, true, user);
            } else {
                resourceInfo = importResource(resourceData, user);
            }
            resourceData.setNewLink(resourceInfo.getLink());
        }
    }

    private <T> List<ResourceExportData> exportResources(Supplier<Collection<TbResourceInfo>> imagesProcessor,
                                                         Supplier<Collection<TbResourceInfo>> resourcesProcessor,
                                                         SecurityUser user) throws ThingsboardException {
        List<TbResourceInfo> resources = new ArrayList<>();
        resources.addAll(imagesProcessor.get());
        resources.addAll(resourcesProcessor.get());
        for (TbResourceInfo resourceInfo : resources) {
            accessControlService.checkPermission(user, Resource.TB_RESOURCE, Operation.READ, resourceInfo.getId(), resourceInfo);
        }

        return resourceService.exportResources(user.getTenantId(), resources);
    }

    private TbResourceInfo importResource(ResourceExportData resourceData, SecurityUser user) throws ThingsboardException {
        TbResource resource = resourceService.toResource(user.getTenantId(), resourceData);
        if (resource.getData() != null) {
            accessControlService.checkPermission(user, Resource.TB_RESOURCE, Operation.CREATE, null, resource);
            return save(resource, user);
        } else {
            accessControlService.checkPermission(user, Resource.TB_RESOURCE, Operation.READ, resource.getId(), resource);
            return resource;
        }
    }

    private Comparator<? super LwM2mObject> getComparator(String sortProperty, String sortOrder) {
        Comparator<LwM2mObject> comparator;
        if ("name".equals(sortProperty)) {
            comparator = Comparator.comparing(LwM2mObject::getName);
        } else {
            comparator = Comparator.comparingLong(LwM2mObject::getId);
        }
        return "DESC".equals(sortOrder) ? comparator.reversed() : comparator;
    }

}
