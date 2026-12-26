// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
import { ChangeDetectorRef, Component, Inject } from '@angular/core';
import { Store } from '@ngrx/store';
import { AppState } from '@core/core.state';
import { EntityComponent } from '../../components/entity/entity.component';
import { UntypedFormBuilder, UntypedFormGroup, Validators } from '@angular/forms';
import { ActionNotificationShow } from '@core/notification/notification.actions';
import { TranslateService } from '@ngx-translate/core';
import {
  Dashboard, DashboardInfo,
  getDashboardAssignedCustomersText,
  isCurrentPublicDashboardCustomer,
  isPublicDashboard
} from '@shared/models/dashboard.models';
import { DashboardService } from '@core/http/dashboard.service';
import { EntityTableConfig } from '@home/models/entity/entities-table-config.models';
import { isEqual } from '@core/utils';
import { EntityType } from '@shared/models/entity-type.models';
import { PageLink } from "@shared/models/page/page-link";
import { SectionService } from '@core/http/section.service';
import { buildSectionSelectOptions, collectSectionSelectionConflicts, Section } from '@shared/models/section.model';
import { NULL_UUID } from '@shared/models/id/has-uuid';
import { Subscription } from 'rxjs';

@Component({
    selector: 'tb-dashboard-form',
    templateUrl: './dashboard-form.component.html',
    styleUrls: ['./dashboard-form.component.scss'],
    standalone: false
})
export class DashboardFormComponent extends EntityComponent<Dashboard, PageLink, DashboardInfo> {

  dashboardScope: 'tenant' | 'customer' | 'customer_user' | 'edge';
  customerId: string;

  publicLink: string;
  assignedCustomersText: string;
  entityType = EntityType;
  sectionOptions: Array<{ value: string; label: string }> = [];
  private sections: Section[] = [];
  private sectionOptionsSubscription?: Subscription;
  customerSectionOptions: Record<string, Array<{value: string; label: string}>> = {};
  private customerSectionsSubscription = new Subscription();

  constructor(protected store: Store<AppState>,
              protected translate: TranslateService,
              private dashboardService: DashboardService,
              private sectionService: SectionService,
              @Inject('entity') protected entityValue: Dashboard,
              @Inject('entitiesTableConfig') protected entitiesTableConfigValue: EntityTableConfig<Dashboard>,
              public fb: UntypedFormBuilder,
              protected cd: ChangeDetectorRef) {
    super(store, fb, entityValue, entitiesTableConfigValue, cd);
    this.updateFields(entityValue);
  }

  ngOnInit() {
    this.dashboardScope = this.entitiesTableConfig.componentsData.dashboardScope;
    this.customerId = this.entitiesTableConfig.componentsData.customerId;
    super.ngOnInit();
    if (this.isAdd && this.dashboardScope === 'tenant') {
      if (!this.entityForm.contains('assignedCustomerIds')) {
        this.entityForm.addControl('assignedCustomerIds', this.fb.control([]));
      }
      this.entityForm.addControl('customerSections', this.fb.group({}));
      this.customerSectionsSubscription.add(this.entityForm.get('assignedCustomerIds').valueChanges.subscribe((ids: string[]) => {
        ids = ids || [];
        const sectionsForm = this.entityForm.get('customerSections') as UntypedFormGroup;
        Object.keys(sectionsForm.controls).filter(id => !ids.includes(id)).forEach(id => sectionsForm.removeControl(id));
        ids.forEach(id => {
          if (!sectionsForm.contains(id)) {
            sectionsForm.addControl(id, this.fb.control([]));
            this.customerSectionsSubscription.add(this.sectionService.getCustomerSectionsTree(id).subscribe(sections => {
              this.customerSectionOptions[id] = buildSectionSelectOptions(sections);
              this.cd.markForCheck();
            }));
          }
        });
      }));
    }
    this.entityForm.get('sectionIds')?.patchValue(this.extractSectionIds(this.entity), {emitEvent: false});
    this.reloadSectionOptions();
  }

  ngOnDestroy(): void {
    this.sectionOptionsSubscription?.unsubscribe();
    this.customerSectionsSubscription.unsubscribe();
    super.ngOnDestroy();
  }

  isCustomerDashboardScope(): boolean {
    return this.dashboardScope === 'customer' || this.dashboardScope === 'customer_user';
  }

  isPublic(entity: Dashboard): boolean {
    return isPublicDashboard(entity);
  }

  isCurrentPublicCustomer(entity: Dashboard): boolean {
    return isCurrentPublicDashboardCustomer(entity, this.customerId);
  }

  hideDelete() {
    if (this.entitiesTableConfig) {
      return !this.entitiesTableConfig.deleteEnabled(this.entity);
    } else {
      return false;
    }
  }

  buildForm(entity: Dashboard): UntypedFormGroup {
    this.updateFields(entity);
    const form = this.fb.group(
      {
        title: [entity ? entity.title : '', [Validators.required, Validators.maxLength(255)]],
        image: [entity ? entity.image : null],
        mobileHide: [entity ? entity.mobileHide : false],
        mobileOrder: [entity ? entity.mobileOrder : null, [Validators.pattern(/^-?[0-9]+$/)]],
        sectionIds: [this.extractSectionIds(entity)],
        configuration: this.fb.group(
          {
            description: [entity && entity.configuration ? entity.configuration.description : ''],
          }
        )
      }
    );
    if (this.isAdd) {
      form.addControl('assignedCustomerIds', this.fb.control([]));
    }

    return form;
  }

  updateForm(entity: Dashboard) {
    this.updateFields(entity);
    this.entityForm.patchValue({title: entity.title});
    this.entityForm.patchValue({image: entity.image});
    this.entityForm.patchValue({mobileHide: entity.mobileHide});
    this.entityForm.patchValue({mobileOrder: entity.mobileOrder});
    this.entityForm.patchValue({sectionIds: this.extractSectionIds(entity)});
    this.entityForm.patchValue({configuration: {description: entity.configuration ? entity.configuration.description : ''}});
    this.reloadSectionOptions();
  }

  prepareFormValue(formValue: any): any {
    const preparedValue = super.prepareFormValue(formValue);
    preparedValue.configuration = {...(this.entity.configuration || {}), ...(preparedValue.configuration || {})};
    if (this.isCustomerDashboardScope() && this.customerId && this.customerId !== NULL_UUID) {
      const sectionAssignment = {
        customerId: {
          id: this.customerId,
          entityType: EntityType.CUSTOMER
        },
        sectionIds: (preparedValue.sectionIds || []).map((sectionId) => ({id: sectionId}))
      };
      const otherAssignments = (this.entity.sectionAssignments || [])
        .filter((assignment) => assignment.customerId?.id !== this.customerId);
      preparedValue.sectionAssignments = [...otherAssignments, sectionAssignment];
    } else if (this.isAdd && this.dashboardScope === 'tenant') {
      preparedValue.sectionAssignments = (preparedValue.assignedCustomerIds || []).map((id: string) => ({
        customerId: {id, entityType: EntityType.CUSTOMER},
        sectionIds: (preparedValue.customerSections?.[id] || []).map((sectionId: string) => ({id: sectionId}))
      }));
    } else {
      preparedValue.sectionAssignments = this.entity.sectionAssignments;
    }
    delete preparedValue.sectionIds;
    delete preparedValue.customerSections;
    return preparedValue;
  }

  isSectionOptionDisabled(sectionId: string): boolean {
    const selectedIds = this.entityForm.get('sectionIds')?.value || [];
    return !selectedIds.includes(sectionId) && collectSectionSelectionConflicts(selectedIds, this.sections).has(sectionId);
  }

  private extractSectionIds(entity: Dashboard): string[] {
    if (!entity?.sectionAssignments?.length || !this.customerId) {
      return [];
    }
    return entity.sectionAssignments
      .find((assignment) => assignment.customerId?.id === this.customerId)?.sectionIds?.map((sectionId) => sectionId.id) || [];
  }

  private reloadSectionOptions(): void {
    this.sectionOptionsSubscription?.unsubscribe();
    if (!this.isCustomerDashboardScope() || !this.customerId || this.customerId === NULL_UUID) {
      this.sections = [];
      this.sectionOptions = [];
      return;
    }
    this.sectionOptionsSubscription = this.sectionService.getCustomerSectionsTree(this.customerId).subscribe((sections) => {
      this.sections = sections;
      this.sectionOptions = buildSectionSelectOptions(sections)
        .filter((option) => option.value)
        .map((option) => ({value: option.value, label: option.label}));
      const selectedSectionIds = (this.entityForm.get('sectionIds')?.value || [])
        .filter((sectionId) => this.sectionOptions.some((option) => option.value === sectionId));
      this.entityForm.get('sectionIds')?.patchValue(selectedSectionIds, {emitEvent: false});
      this.cd.markForCheck();
    });
  }

  onPublicLinkCopied($event) {
    this.store.dispatch(new ActionNotificationShow(
      {
        message: this.translate.instant('dashboard.public-link-copied-message'),
        type: 'success',
        duration: 750,
        verticalPosition: 'bottom',
        horizontalPosition: 'right'
      }));
  }

  onDashboardIdCopied($event) {
    this.store.dispatch(new ActionNotificationShow(
      {
        message: this.translate.instant('dashboard.idCopiedMessage'),
        type: 'success',
        duration: 750,
        verticalPosition: 'bottom',
        horizontalPosition: 'right'
      }));
  }

  private updateFields(entity: Dashboard): void {
    if (entity && !isEqual(entity, {})) {
      this.assignedCustomersText = getDashboardAssignedCustomersText(entity);
      this.publicLink = this.dashboardService.getPublicDashboardLink(entity);
    }
  }
}
