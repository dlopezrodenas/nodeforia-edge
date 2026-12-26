// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { forkJoin, Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';
import { Store } from '@ngrx/store';
import { AppState } from '@core/core.state';
import { getCurrentAuthUser } from '@core/auth/auth.selectors';
import { AuthUser, User } from '@shared/models/user.model';
import { Authority } from '@shared/models/authority.enum';
import { SectionService } from '@core/http/section.service';
import {
  Section,
  SECTION_TREE_ROOT,
  buildSectionHierarchyIndex,
  collectSectionDescendantIds
} from '@shared/models/section.model';
import { DeviceService } from '@core/http/device.service';
import { AssetService } from '@core/http/asset.service';
import { EntityViewService } from '@core/http/entity-view.service';
import { DashboardService } from '@core/http/dashboard.service';
import { UserService } from '@core/http/user.service';
import { MAX_SAFE_PAGE_SIZE, PageLink } from '@shared/models/page/page-link';
import { DeviceInfo } from '@shared/models/device.models';
import { AssetInfo } from '@shared/models/asset.models';
import { EntityViewInfo } from '@shared/models/entity-view.models';
import { DashboardInfo } from '@shared/models/dashboard.models';

interface HierarchyListItem {
  id: string;
  name: string;
  description?: string;
  route?: string;
}

interface SectionHierarchyContent {
  devices: HierarchyListItem[];
  assets: HierarchyListItem[];
  entityViews: HierarchyListItem[];
  dashboards: HierarchyListItem[];
  users: HierarchyListItem[];
}

interface SectionHierarchyNode {
  section: Section;
  directAccess: boolean;
  expanded: boolean;
  content: SectionHierarchyContent;
  children: SectionHierarchyNode[];
  totalItems: number;
}

@Component({
  selector: 'nf-customer-section-hierarchy',
  templateUrl: './customer-section-hierarchy.component.html',
  styleUrls: ['./customer-section-hierarchy.component.scss'],
  standalone: false
})
export class CustomerSectionHierarchyComponent implements OnInit {

  readonly authority = Authority;

  loading = false;
  customerId?: string;
  authUser?: AuthUser;
  rootNodes: SectionHierarchyNode[] = [];
  visibleRootSections: Section[] = [];
  unassignedContent: SectionHierarchyContent = this.createEmptyContent();
  hasDirectSections = false;

  private sectionMap = new Map<string, Section>();
  private childrenMap = new Map<string, Section[]>();

  constructor(private store: Store<AppState>,
              private route: ActivatedRoute,
              private sectionService: SectionService,
              private deviceService: DeviceService,
              private assetService: AssetService,
              private entityViewService: EntityViewService,
              private dashboardService: DashboardService,
              private userService: UserService) {
  }

  ngOnInit(): void {
    this.authUser = getCurrentAuthUser(this.store);
    this.customerId = this.route.snapshot.paramMap.get('customerId') || this.authUser?.customerId;
    this.hasDirectSections = !!this.authUser?.sectionIds?.length;
    if (this.customerId) {
      this.loadHierarchy();
    }
  }

  trackById(_index: number, item: {id: string}): string {
    return item.id;
  }

  hasAnyItems(content: SectionHierarchyContent): boolean {
    return content.devices.length > 0
      || content.assets.length > 0
      || content.entityViews.length > 0
      || content.dashboards.length > 0
      || content.users.length > 0;
  }

  expandAllSections(): void {
    this.rootNodes.forEach((node) => this.setExpandedRecursively(node, true));
  }

  collapseAllSections(): void {
    this.rootNodes.forEach((node) => this.setExpandedRecursively(node, false));
  }

  buildSectionRoute(_sectionId: string): string[] {
    return ['/customers', this.customerId, 'sections'];
  }

  private loadHierarchy(): void {
    const customerId = this.customerId;
    if (!customerId) {
      return;
    }
    this.loading = true;
    const pageLink = new PageLink(MAX_SAFE_PAGE_SIZE);
    forkJoin({
      sections: this.sectionService.getCustomerSectionsTree(customerId),
      devices: this.fetchAll(() => this.deviceService.getCustomerDeviceInfos(customerId, pageLink)),
      assets: this.fetchAll(() => this.assetService.getCustomerAssetInfos(customerId, pageLink)),
      entityViews: this.fetchAll(() => this.entityViewService.getCustomerEntityViewInfos(customerId, pageLink)),
      dashboards: this.fetchAll(() => this.dashboardService.getCustomerDashboards(customerId, pageLink)),
      users: this.fetchUsers(customerId, pageLink)
    }).pipe(
      finalize(() => this.loading = false)
    ).subscribe(({sections, devices, assets, entityViews, dashboards, users}) => {
      const {sectionMap, childrenMap} = buildSectionHierarchyIndex(sections);
      this.sectionMap = sectionMap;
      this.childrenMap = childrenMap;
      const visibleSectionIds = this.resolveVisibleSectionIds(sections);
      const rootSectionIds = this.resolveRootSectionIds();
      this.visibleRootSections = rootSectionIds
        .map((sectionId) => this.sectionMap.get(sectionId))
        .filter((section): section is Section => !!section);
      const contentMap = new Map<string, SectionHierarchyContent>();
      visibleSectionIds.forEach((sectionId) => contentMap.set(sectionId, this.createEmptyContent()));
      this.unassignedContent = this.createEmptyContent();

      this.groupDevices(devices, visibleSectionIds, contentMap);
      this.groupAssets(assets, visibleSectionIds, contentMap);
      this.groupEntityViews(entityViews, visibleSectionIds, contentMap);
      this.groupDashboards(dashboards, visibleSectionIds, contentMap);
      this.groupUsers(users, visibleSectionIds, contentMap);
      contentMap.forEach((content) => this.sortContent(content));
      this.sortContent(this.unassignedContent);

      this.rootNodes = rootSectionIds
        .map((sectionId) => this.buildNode(sectionId, contentMap))
        .filter((node): node is SectionHierarchyNode => !!node);
    });
  }

  private fetchAll<T>(request: () => Observable<{data: T[]}>): Observable<T[]> {
    return request().pipe(map((pageData) => pageData.data || []));
  }

  private fetchUsers(customerId: string, pageLink: PageLink): Observable<User[]> {
    if (this.authUser?.authority === Authority.CUSTOMER_USER) {
      return this.fetchAll(() => this.userService.getUsers(pageLink));
    }
    return this.fetchAll(() => this.userService.getCustomerUsers(customerId, pageLink));
  }

  private resolveVisibleSectionIds(sections: Section[]): Set<string> {
    const visibleSectionIds = new Set<string>();
    const directSectionIds = (this.authUser?.sectionIds || []).filter((sectionId) => this.sectionMap.has(sectionId));
    if (directSectionIds.length) {
      directSectionIds.forEach((sectionId) => {
        visibleSectionIds.add(sectionId);
        collectSectionDescendantIds(sectionId, this.childrenMap).forEach((childId) => visibleSectionIds.add(childId));
      });
    } else {
      sections.forEach((section) => visibleSectionIds.add(section.id.id));
    }
    return visibleSectionIds;
  }

  private resolveRootSectionIds(): string[] {
    const directSectionIds = (this.authUser?.sectionIds || []).filter((sectionId) => this.sectionMap.has(sectionId));
    if (directSectionIds.length) {
      return [...directSectionIds].sort((first, second) =>
        (this.sectionMap.get(first)?.name || '').localeCompare(this.sectionMap.get(second)?.name || ''));
    }
    return (this.childrenMap.get(SECTION_TREE_ROOT) || []).map((section) => section.id.id);
  }

  private buildNode(sectionId: string, contentMap: Map<string, SectionHierarchyContent>): SectionHierarchyNode | null {
    const section = this.sectionMap.get(sectionId);
    if (!section) {
      return null;
    }
    const children = (this.childrenMap.get(sectionId) || [])
      .map((childSection) => this.buildNode(childSection.id.id, contentMap))
      .filter((child): child is SectionHierarchyNode => !!child);
    const content = contentMap.get(sectionId) || this.createEmptyContent();
    return {
      section,
      directAccess: (this.authUser?.sectionIds || []).includes(sectionId),
      expanded: (this.authUser?.sectionIds || []).includes(sectionId) || children.length === 0,
      content,
      children,
      totalItems: this.countContentItems(content)
    };
  }

  private groupDevices(devices: DeviceInfo[], visibleSectionIds: Set<string>, contentMap: Map<string, SectionHierarchyContent>): void {
    devices.forEach((device) => {
      const item = {
        id: device.id.id,
        name: device.name,
        description: device.label || device.type,
        route: this.buildDeviceRoute(device.id.id)
      };
      this.assignItems(device.sectionIds?.map((sectionId) => sectionId.id), item, contentMap, visibleSectionIds, 'devices');
    });
  }

  private groupAssets(assets: AssetInfo[], visibleSectionIds: Set<string>, contentMap: Map<string, SectionHierarchyContent>): void {
    assets.forEach((asset) => {
      const item = {
        id: asset.id.id,
        name: asset.name,
        description: asset.label || asset.type,
        route: this.buildAssetRoute(asset.id.id)
      };
      this.assignItems(asset.sectionIds?.map((sectionId) => sectionId.id), item, contentMap, visibleSectionIds, 'assets');
    });
  }

  private groupEntityViews(entityViews: EntityViewInfo[], visibleSectionIds: Set<string>, contentMap: Map<string, SectionHierarchyContent>): void {
    entityViews.forEach((entityView) => {
      const item = {
        id: entityView.id.id,
        name: entityView.name,
        description: entityView.type,
        route: `/entities/entityViews/${entityView.id.id}`
      };
      this.assignItems(entityView.sectionIds?.map((sectionId) => sectionId.id), item, contentMap, visibleSectionIds, 'entityViews');
    });
  }

  private groupDashboards(dashboards: DashboardInfo[], visibleSectionIds: Set<string>, contentMap: Map<string, SectionHierarchyContent>): void {
    dashboards.forEach((dashboard) => {
      const sectionIds = dashboard.sectionAssignments
        ?.find((assignment) => assignment.customerId?.id === this.customerId)
        ?.sectionIds?.map((sectionId) => sectionId.id);
      const item = {
        id: dashboard.id.id,
        name: dashboard.title || dashboard.id.id,
        route: this.buildDashboardRoute(dashboard.id.id)
      };
      this.assignItems(sectionIds, item, contentMap, visibleSectionIds, 'dashboards');
    });
  }

  private groupUsers(users: User[], visibleSectionIds: Set<string>, contentMap: Map<string, SectionHierarchyContent>): void {
    users.forEach((user) => {
      const fullName = [user.firstName, user.lastName].filter(Boolean).join(' ').trim();
      const item = {
        id: user.id.id,
        name: user.email,
        description: fullName || undefined,
        route: this.authUser?.authority === Authority.TENANT_ADMIN ? `/customers/${this.customerId}/users/${user.id.id}` : undefined
      };
      this.assignItems(user.sectionIds?.map((sectionId) => sectionId.id), item, contentMap, visibleSectionIds, 'users');
    });
  }

  private assignItems(
    sectionIds: string[] | undefined,
    item: HierarchyListItem,
    contentMap: Map<string, SectionHierarchyContent>,
    visibleSectionIds: Set<string>,
    target: keyof SectionHierarchyContent
  ): void {
    const normalizedSectionIds = [...new Set((sectionIds || []).filter(Boolean))];
    if (!normalizedSectionIds.length) {
      this.unassignedContent[target].push(item);
      return;
    }
    normalizedSectionIds
      .filter((sectionId) => visibleSectionIds.has(sectionId))
      .forEach((sectionId) => contentMap.get(sectionId)?.[target].push(item));
  }

  private countContentItems(content: SectionHierarchyContent): number {
    return content.devices.length
      + content.assets.length
      + content.entityViews.length
      + content.dashboards.length
      + content.users.length;
  }

  private createEmptyContent(): SectionHierarchyContent {
    return {
      devices: [],
      assets: [],
      entityViews: [],
      dashboards: [],
      users: []
    };
  }

  private sortContent(content: SectionHierarchyContent): void {
    const byName = (first: HierarchyListItem, second: HierarchyListItem) => first.name.localeCompare(second.name);
    content.devices.sort(byName);
    content.assets.sort(byName);
    content.entityViews.sort(byName);
    content.dashboards.sort(byName);
    content.users.sort(byName);
  }

  private setExpandedRecursively(node: SectionHierarchyNode, expanded: boolean): void {
    node.expanded = expanded;
    node.children.forEach((child) => this.setExpandedRecursively(child, expanded));
  }

  private buildDeviceRoute(deviceId: string): string {
    if (this.authUser?.authority === Authority.TENANT_ADMIN && this.customerId) {
      return `/customers/${this.customerId}/devices/${deviceId}`;
    }
    return `/entities/devices/${deviceId}`;
  }

  private buildAssetRoute(assetId: string): string {
    if (this.authUser?.authority === Authority.TENANT_ADMIN && this.customerId) {
      return `/customers/${this.customerId}/assets/${assetId}`;
    }
    return `/entities/assets/${assetId}`;
  }

  private buildDashboardRoute(dashboardId: string): string {
    if (this.authUser?.authority === Authority.TENANT_ADMIN && this.customerId) {
      return `/customers/${this.customerId}/dashboards/${dashboardId}`;
    }
    return `/dashboards/${dashboardId}`;
  }
}
