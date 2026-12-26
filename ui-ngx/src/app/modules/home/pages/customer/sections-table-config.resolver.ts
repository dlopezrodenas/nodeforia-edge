// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
import { Injectable } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Observable } from 'rxjs';
import { map, tap } from 'rxjs/operators';
import { DateEntityTableColumn, EntityTableColumn, EntityTableConfig } from '@home/models/entity/entities-table-config.models';
import { EntityType, entityTypeResources, entityTypeTranslations } from '@shared/models/entity-type.models';
import { Section } from '@shared/models/section.model';
import { SectionService } from '@core/http/section.service';
import { CustomerService } from '@core/http/customer.service';
import { BroadcastService } from '@core/services/broadcast.service';
import { TranslateService } from '@ngx-translate/core';
import { SectionComponent } from '@home/pages/customer/section.component';
import { SectionTabsComponent } from '@home/pages/customer/section-tabs.component';

@Injectable()
export class SectionsTableConfigResolver {

  constructor(private sectionService: SectionService,
              private customerService: CustomerService,
              private broadcast: BroadcastService,
              private translate: TranslateService,
              private datePipe: DatePipe) {
  }

  resolve(customerId: string, readonly: boolean): Observable<EntityTableConfig<Section>> {
    const config: EntityTableConfig<Section> = new EntityTableConfig<Section>();
    config.entityType = EntityType.SECTION;
    config.entityTranslations = entityTypeTranslations.get(EntityType.SECTION);
    config.entityResources = entityTypeResources.get(EntityType.SECTION);
    config.entityComponent = SectionComponent;
    config.entityTabsComponent = SectionTabsComponent;
    config.pageMode = false;
    config.entityTitle = section => section?.name;
    config.columns = [
      new DateEntityTableColumn<Section>('createdTime', 'common.created-time', this.datePipe, '160px'),
      new EntityTableColumn<Section>('name', 'section.name', '32%'),
      new EntityTableColumn<Section>('parentSectionId', 'section.parent', '24%',
        section => section.parentSectionId?.id ? (config.componentsData.parentNames.get(section.parentSectionId.id) || '') : this.translate.instant('section.root-section')),
      new EntityTableColumn<Section>('additionalInfo', 'section.description', '44%',
        section => section.additionalInfo?.description || '')
    ];
    config.deleteEntityTitle = section => this.translate.instant('section.delete-section-title', { sectionName: section.name });
    config.deleteEntityContent = () => this.translate.instant('section.delete-section-text');
    config.deleteEntitiesTitle = count => this.translate.instant('section.delete-sections-title', { count });
    config.deleteEntitiesContent = () => this.translate.instant('section.delete-sections-text');
    config.componentsData = {
      customerId,
      readonly,
      preferredParentSectionId: null,
      parentNames: new Map<string, string>()
    };
    config.addEnabled = !readonly;
    config.entitiesDeleteEnabled = !readonly;
    config.detailsReadonly = () => readonly;
    config.deleteEnabled = section => !readonly && !!section?.id?.id && !config.componentsData.parents?.has(section.id.id);
    config.entitySelectionEnabled = section => config.deleteEnabled(section);
    config.entitiesFetchFunction = pageLink => this.sectionService.getCustomerSections(customerId, pageLink);
    config.loadEntity = id => this.sectionService.getSection(id.id);
    config.saveEntity = section => this.sectionService.saveSection(section).pipe(
      tap(() => this.broadcast.broadcast('sectionSaved'))
    );
    config.deleteEntity = id => this.sectionService.deleteSection(id.id).pipe(
      tap(() => this.broadcast.broadcast('sectionSaved'))
    );

    return this.customerService.getCustomer(customerId).pipe(
      map(customer => {
        config.tableTitle = `${customer.title}: ${this.translate.instant('section.sections')}`;
        return config;
      })
    );
  }

  setParentNames(config: EntityTableConfig<Section>, sections: Section[]): void {
    const parentNames = new Map<string, string>();
    for (const section of sections) {
      if (section?.id?.id) {
        parentNames.set(section.id.id, section.name);
      }
    }
    config.componentsData.parentNames = parentNames;
    config.componentsData.parents = new Set(sections.map(section => section.parentSectionId?.id).filter(Boolean));
  }
}
