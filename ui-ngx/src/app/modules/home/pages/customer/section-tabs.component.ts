// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
import { Component } from '@angular/core';
import { Store } from '@ngrx/store';
import { AppState } from '@core/core.state';
import { EntityTabsComponent } from '@home/components/entity/entity-tabs.component';
import { Section, buildSectionHierarchyIndex, buildSectionPath } from '@shared/models/section.model';
import { SectionService } from '@core/http/section.service';

@Component({
  selector: 'nf-section-tabs',
  templateUrl: './section-tabs.component.html',
  styleUrls: ['./section-tabs.component.scss'],
  standalone: false
})
export class SectionTabsComponent extends EntityTabsComponent<Section> {

  parentSection?: Section;
  childSections: Section[] = [];
  pathSections: Section[] = [];

  constructor(protected store: Store<AppState>,
              private sectionService: SectionService) {
    super(store);
  }

  protected override setEntity(entity: Section): void {
    super.setEntity(entity);
    const customerId = entity?.customerId?.id || this.entitiesTableConfig?.componentsData?.customerId;
    if (!customerId || !entity?.id?.id) {
      this.parentSection = null;
      this.childSections = [];
      this.pathSections = [];
      return;
    }
    this.sectionService.getCustomerSectionsTree(customerId).subscribe((sections) => {
      const { sectionMap, childrenMap } = buildSectionHierarchyIndex(sections);
      this.parentSection = entity.parentSectionId?.id ? sectionMap.get(entity.parentSectionId.id) : null;
      this.childSections = childrenMap.get(entity.id.id) || [];
      this.pathSections = buildSectionPath(entity, sectionMap);
    });
  }
}
