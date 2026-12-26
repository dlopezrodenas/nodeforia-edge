// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
import { Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges } from '@angular/core';
import { Store } from '@ngrx/store';
import { AppState } from '@core/core.state';
import { ActivatedRoute } from '@angular/router';
import { BroadcastService } from '@core/services/broadcast.service';
import { Subscription } from 'rxjs';
import { DialogService } from '@core/services/dialog.service';
import { TranslateService } from '@ngx-translate/core';
import { getCurrentAuthUser } from '@core/auth/auth.selectors';
import { EntityTableConfig } from '@home/models/entity/entities-table-config.models';
import { Section, SECTION_TREE_ROOT, buildSectionHierarchyIndex } from '@shared/models/section.model';
import { SectionService } from '@core/http/section.service';
import { SectionsTableConfigResolver } from '@home/pages/customer/sections-table-config.resolver';
import { LoadNodesCallback, NavTreeEditCallbacks, NavTreeNode, NodeSearchCallback, NodeSelectedCallback } from '@shared/components/nav-tree.component';
import { UserRolePermissionService } from '@core/auth/user-role-permission.service';
import { UserRoleCapability } from '@shared/models/user-role-capability.enum';

@Component({
  selector: 'nf-customer-sections-manager',
  templateUrl: './customer-sections-manager.component.html',
  styleUrls: ['./customer-sections-manager.component.scss'],
  standalone: false
})
export class CustomerSectionsManagerComponent implements OnInit, OnChanges, OnDestroy {

  @Input() customerId?: string;
  @Input() active = true;

  entitiesTableConfig?: EntityTableConfig<Section>;
  readonlyMode = false;
  selectedSectionId?: string;

  treeEditCallbacks: NavTreeEditCallbacks = {};

  private sections: Section[] = [];
  private childrenMap = new Map<string, Section[]>();
  private broadcastSubscription?: Subscription;
  private queryParamSubscription?: Subscription;
  private initializedCustomerId?: string;

  loadNodes: LoadNodesCallback = (node, cb) => {
    const parentId = node.id === '#' ? SECTION_TREE_ROOT : node.id;
    cb(this.toTreeNodes(parentId));
  };

  searchCallback: NodeSearchCallback = (searchText, node) => (node.text || '').toLowerCase().includes(searchText.toLowerCase());

  onNodeSelected: NodeSelectedCallback = (node) => {
    if (!node?.id) {
      return;
    }
    this.selectedSectionId = node.id;
    this.openSelectedSection();
  };

  constructor(private store: Store<AppState>,
              private route: ActivatedRoute,
              private sectionService: SectionService,
              private sectionsTableConfigResolver: SectionsTableConfigResolver,
              private broadcast: BroadcastService,
              private dialogService: DialogService,
              private translate: TranslateService,
              private userRolePermission: UserRolePermissionService) {}

  ngOnInit(): void {
    this.broadcastSubscription = this.broadcast.on('sectionSaved', () => {
      this.reloadTree();
      this.entitiesTableConfig?.updateData(false, true);
    });
    this.queryParamSubscription = this.route.queryParamMap.subscribe(() => {
      this.applySelectedSectionFromRoute();
    });
    this.initializeIfNeeded();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes.customerId || changes.active) {
      this.initializeIfNeeded();
    }
  }

  ngOnDestroy(): void {
    this.broadcastSubscription?.unsubscribe();
    this.queryParamSubscription?.unsubscribe();
  }

  canManageSections(): boolean {
    return !this.readonlyMode;
  }

  createRootSection(event: Event): void {
    if (!this.canManageSections()) {
      return;
    }
    this.prepareDraft(null);
    this.entitiesTableConfig?.getTable()?.addEntity(event);
  }

  createChildSection(event: Event): void {
    if (!this.canManageSections() || !this.selectedSectionId) {
      return;
    }
    this.prepareDraft(this.selectedSectionId);
    this.entitiesTableConfig?.getTable()?.addEntity(event);
  }

  editSelectedSection(): void {
    this.openSelectedSection();
  }

  canDeleteSelectedSection(): boolean {
    return this.canManageSections() && !!this.selectedSectionId && !this.childrenMap.get(this.selectedSectionId)?.length;
  }

  deleteSelectedSection(event: Event): void {
    if (!this.canDeleteSelectedSection()) {
      return;
    }
    event.stopPropagation();
    const section = this.sections.find(item => item.id.id === this.selectedSectionId);
    if (!section) {
      return;
    }
    this.dialogService.confirm(
      this.translate.instant('section.delete-section-title', { sectionName: section.name }),
      this.translate.instant('section.delete-section-text'),
      this.translate.instant('action.no'),
      this.translate.instant('action.yes'),
      true
    ).subscribe((confirmed) => {
      if (confirmed) {
        this.sectionService.deleteSection(section.id.id).subscribe(() => {
          this.selectedSectionId = null;
          this.broadcast.broadcast('sectionSaved');
        });
      }
    });
  }

  refreshTree(): void {
    this.reloadTree();
  }

  private initializeIfNeeded(): void {
    const resolvedCustomerId = this.customerId || this.route.snapshot.paramMap.get('customerId') || getCurrentAuthUser(this.store)?.customerId;
    if (!this.active || !resolvedCustomerId || this.initializedCustomerId === resolvedCustomerId) {
      return;
    }
    this.customerId = resolvedCustomerId;
    this.initializedCustomerId = resolvedCustomerId;
    this.readonlyMode = !this.userRolePermission.hasCapability(UserRoleCapability.MANAGE_SECTIONS);
    this.sectionsTableConfigResolver.resolve(resolvedCustomerId, this.readonlyMode).subscribe((config) => {
      this.entitiesTableConfig = config;
      this.reloadTree();
    });
  }

  private reloadTree(): void {
    if (!this.customerId) {
      return;
    }
    this.sectionService.getCustomerSectionsTree(this.customerId).subscribe((sections) => {
      this.sections = sections;
      this.childrenMap = buildSectionHierarchyIndex(sections).childrenMap;
      this.applySelectedSectionFromRoute();
      if (this.selectedSectionId && !this.sections.some((section) => section.id.id === this.selectedSectionId)) {
        this.selectedSectionId = null;
      }
      this.sectionsTableConfigResolver.setParentNames(this.entitiesTableConfig, sections);
      this.treeEditCallbacks.refreshNode?.('#');
      this.revealSelectedSection();
    });
  }

  private toTreeNodes(parentId: string): NavTreeNode[] {
    return (this.childrenMap.get(parentId) || []).map((section) => ({
      id: section.id.id,
      text: section.name,
      icon: false,
      state: {
        opened: true,
        loaded: false
      },
      children: !!(this.childrenMap.get(section.id.id)?.length)
    }));
  }

  private openSelectedSection(): void {
    if (!this.selectedSectionId || !this.entitiesTableConfig) {
      return;
    }
    this.sectionService.getSection(this.selectedSectionId).subscribe((section) => {
      this.entitiesTableConfig.toggleEntityDetails(undefined, section);
    });
  }

  private prepareDraft(parentSectionId: string | null): void {
    if (this.entitiesTableConfig?.componentsData) {
      this.entitiesTableConfig.componentsData.preferredParentSectionId = parentSectionId;
    }
  }

  private applySelectedSectionFromRoute(): void {
    const routeSectionId = this.route.snapshot.queryParamMap.get('selectedSectionId');
    if (routeSectionId) {
      this.selectedSectionId = routeSectionId;
    }
  }

  private revealSelectedSection(): void {
    if (!this.selectedSectionId || !this.treeEditCallbacks.selectNode) {
      return;
    }
    const ancestorIds: string[] = [];
    let currentSection = this.sections.find((section) => section.id.id === this.selectedSectionId);
    while (currentSection?.parentSectionId?.id) {
      ancestorIds.unshift(currentSection.parentSectionId.id);
      currentSection = this.sections.find((section) => section.id.id === currentSection.parentSectionId.id);
    }

    const openNextAncestor = (index: number) => {
      if (index >= ancestorIds.length) {
        this.treeEditCallbacks.selectNode?.(this.selectedSectionId);
        this.openSelectedSection();
        return;
      }
      const ancestorId = ancestorIds[index];
      if (!this.treeEditCallbacks.openNode) {
        openNextAncestor(index + 1);
        return;
      }
      this.treeEditCallbacks.openNode(ancestorId, () => openNextAncestor(index + 1));
    };

    setTimeout(() => openNextAncestor(0));
  }
}
