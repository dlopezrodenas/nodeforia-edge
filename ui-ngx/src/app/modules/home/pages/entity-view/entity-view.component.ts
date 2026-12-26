// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
import { ChangeDetectorRef, Component, Inject } from '@angular/core';
import { Store } from '@ngrx/store';
import { AppState } from '@core/core.state';
import { EntityComponent } from '../../components/entity/entity.component';
import { UntypedFormBuilder, UntypedFormGroup, Validators } from '@angular/forms';
import { EntityType } from '@shared/models/entity-type.models';
import { NULL_UUID } from '@shared/models/id/has-uuid';
import { ActionNotificationShow } from '@core/notification/notification.actions';
import { TranslateService } from '@ngx-translate/core';
import { EntityViewInfo } from '@app/shared/models/entity-view.models';
import { Observable, Subscription } from 'rxjs';
import { DataKeyType } from '@shared/models/telemetry/telemetry.models';
import { EntityId } from '@app/shared/models/id/entity-id';
import { EntityTableConfig } from '@home/models/entity/entities-table-config.models';
import { SectionService } from '@core/http/section.service';
import { buildSectionSelectOptions, collectSectionSelectionConflicts, Section } from '@shared/models/section.model';
import { UserRolePermissionService } from '@core/auth/user-role-permission.service';
import { UserRoleCapability } from '@shared/models/user-role-capability.enum';

@Component({
    selector: 'tb-entity-view',
    templateUrl: './entity-view.component.html',
    styleUrls: ['./entity-view.component.scss'],
    standalone: false
})
export class EntityViewComponent extends EntityComponent<EntityViewInfo> {

  entityType = EntityType;

  dataKeyType = DataKeyType;

  entityViewScope: 'tenant' | 'customer' | 'customer_user' | 'edge' | 'edge_customer_user';

  sectionOptions: Array<{ value: string; label: string }> = [];

  allowedEntityTypes = [EntityType.DEVICE, EntityType.ASSET];
  private selectedCustomerId: string;
  private sections: Section[] = [];
  private sectionOptionsSubscription?: Subscription;

  maxStartTimeMs: Observable<number | null>;
  minEndTimeMs: Observable<number | null>;

  selectedEntityId: Observable<EntityId | null>;

  constructor(protected store: Store<AppState>,
              protected translate: TranslateService,
              private sectionService: SectionService,
              private userRolePermission: UserRolePermissionService,
              @Inject('entity') protected entityValue: EntityViewInfo,
              @Inject('entitiesTableConfig') protected entitiesTableConfigValue: EntityTableConfig<EntityViewInfo>,
              public fb: UntypedFormBuilder,
              protected cd: ChangeDetectorRef) {
    super(store, fb, entityValue, entitiesTableConfigValue, cd);
  }

  ngOnInit() {
    this.entityViewScope = this.entitiesTableConfig.componentsData.entityViewScope;
    super.ngOnInit();
    this.maxStartTimeMs = this.entityForm.get('endTimeMs').valueChanges;
    this.minEndTimeMs = this.entityForm.get('startTimeMs').valueChanges;
    this.selectedEntityId = this.entityForm.get('entityId').valueChanges;
    this.reloadSectionOptions(this.getCustomerIdValue(this.entity?.customerId || this.entitiesTableConfig.componentsData.customerId));
  }

  ngOnDestroy(): void {
    this.sectionOptionsSubscription?.unsubscribe();
    super.ngOnDestroy();
  }

  hideDelete() {
    if (this.entitiesTableConfig) {
      return !this.entitiesTableConfig.deleteEnabled(this.entity);
    } else {
      return false;
    }
  }

  isAssignedToCustomer(entity: EntityViewInfo): boolean {
    return entity && entity.customerId && entity.customerId.id !== NULL_UUID;
  }

  buildForm(entity: EntityViewInfo): UntypedFormGroup {
    return this.fb.group(
      {
        name: [entity ? entity.name : '', [Validators.required, Validators.maxLength(255)]],
        type: [entity ? entity.type : null, Validators.required],
        entityId: [entity ? entity.entityId : null, [Validators.required]],
        sectionIds: [entity?.sectionIds?.map(sectionId => sectionId.id) || []],
        startTimeMs: [entity ? entity.startTimeMs : null],
        endTimeMs: [entity ? entity.endTimeMs : null],
        keys: this.fb.group(
          {
            attributes: this.fb.group(
              {
                cs: [entity && entity.keys && entity.keys.attributes ? entity.keys.attributes.cs : null],
                sh: [entity && entity.keys && entity.keys.attributes ? entity.keys.attributes.sh : null],
                ss: [entity && entity.keys && entity.keys.attributes ? entity.keys.attributes.ss : null],
              }
            ),
            timeseries: [entity && entity.keys && entity.keys.timeseries ? entity.keys.timeseries : null]
          }
        ),
        additionalInfo: this.fb.group(
          {
            description: [entity && entity.additionalInfo ? entity.additionalInfo.description : ''],
          }
        )
      }
    );
  }

  updateForm(entity: EntityViewInfo) {
    this.entityForm.patchValue({name: entity.name});
    this.entityForm.patchValue({type: entity.type});
    this.entityForm.patchValue({entityId: entity.entityId});
    this.entityForm.patchValue({sectionIds: entity.sectionIds?.map(sectionId => sectionId.id) || []});
    this.entityForm.patchValue({startTimeMs: entity.startTimeMs});
    this.entityForm.patchValue({endTimeMs: entity.endTimeMs});
    this.entityForm.patchValue({
      keys:
        {
          attributes: {
            cs: entity.keys && entity.keys.attributes ? entity.keys.attributes.cs : null,
            sh: entity.keys && entity.keys.attributes ? entity.keys.attributes.sh : null,
            ss: entity.keys && entity.keys.attributes ? entity.keys.attributes.ss : null,
          },
          timeseries: entity.keys && entity.keys.timeseries ? entity.keys.timeseries : null
        }
    });
    this.entityForm.patchValue({additionalInfo: {description: entity.additionalInfo ? entity.additionalInfo.description : ''}});
    this.reloadSectionOptions(this.getCustomerIdValue(entity.customerId || this.entitiesTableConfig.componentsData.customerId));
  }

  updateFormState() {
    super.updateFormState();
    this.updateSectionControlState();
  }

  prepareFormValue(formValue: any): any {
    const value = super.prepareFormValue(formValue);
    value.sectionIds = (value.sectionIds || []).map((sectionId) => ({id: sectionId}));
    return value;
  }

  isSectionOptionDisabled(sectionId: string): boolean {
    const selectedIds = this.entityForm.get('sectionIds')?.value || [];
    return !selectedIds.includes(sectionId) && collectSectionSelectionConflicts(selectedIds, this.sections).has(sectionId);
  }

  private reloadSectionOptions(customerId: string): void {
    this.sectionOptionsSubscription?.unsubscribe();
    this.selectedCustomerId = customerId;
    if (!customerId || customerId === NULL_UUID) {
      this.sections = [];
      this.sectionOptions = [];
      this.entityForm?.get('sectionIds')?.patchValue([], {emitEvent: false});
      this.updateSectionControlState();
      return;
    }
    this.sectionOptionsSubscription = this.sectionService.getCustomerSectionsTree(customerId).subscribe((sections) => {
      this.sections = sections;
      this.sectionOptions = buildSectionSelectOptions(sections)
        .filter((option) => option.value)
        .map((option) => ({value: option.value, label: option.label}));
      const selectedSectionIds = (this.entityForm.get('sectionIds')?.value || [])
        .filter((sectionId) => this.sectionOptions.some((option) => option.value === sectionId));
      this.entityForm.get('sectionIds')?.patchValue(selectedSectionIds, {emitEvent: false});
      this.updateSectionControlState();
      this.cd.markForCheck();
    });
  }

  canManageSections(): boolean {
    return this.userRolePermission.hasCapability(UserRoleCapability.MANAGE_SECTIONS);
  }

  private updateSectionControlState(): void {
    const sectionControl = this.entityForm?.get('sectionIds');
    if (!sectionControl) {
      return;
    }
    const canSelectSection = this.isEdit
      && this.canManageSections()
      && this.entityViewScope !== 'customer_user'
      && this.entityViewScope !== 'edge_customer_user'
      && this.entityViewScope !== 'edge'
      && this.selectedCustomerId
      && this.selectedCustomerId !== NULL_UUID
      && !this.entity?.customerIsPublic;
    if (canSelectSection) {
      sectionControl.enable({emitEvent: false});
    } else {
      sectionControl.disable({emitEvent: false});
    }
  }

  private getCustomerIdValue(customerValue: any): string {
    return customerValue?.id || customerValue?.entityId?.id || customerValue || null;
  }

  onEntityViewIdCopied($event) {
    this.store.dispatch(new ActionNotificationShow(
      {
        message: this.translate.instant('entity-view.idCopiedMessage'),
        type: 'success',
        duration: 750,
        verticalPosition: 'bottom',
        horizontalPosition: 'right'
      }));
  }
}
