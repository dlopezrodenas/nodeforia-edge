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
import { AssetInfo } from '@app/shared/models/asset.models';
import { EntityTableConfig } from '@home/models/entity/entities-table-config.models';
import { Subscription } from 'rxjs';
import { SectionService } from '@core/http/section.service';
import { buildSectionSelectOptions, collectSectionSelectionConflicts, Section } from '@shared/models/section.model';
import { UserRolePermissionService } from '@core/auth/user-role-permission.service';
import { UserRoleCapability } from '@shared/models/user-role-capability.enum';

@Component({
    selector: 'tb-asset',
    templateUrl: './asset.component.html',
    styleUrls: ['./asset.component.scss'],
    standalone: false
})
export class AssetComponent extends EntityComponent<AssetInfo> {

  entityType = EntityType;

  assetScope: 'tenant' | 'customer' | 'customer_user' | 'edge';

  sectionOptions: Array<{ value: string; label: string }> = [];
  private sections: Section[] = [];
  private sectionOptionsSubscription?: Subscription;
  private customerSubscription?: Subscription;
  private selectedCustomerId: string;

  constructor(protected store: Store<AppState>,
              protected translate: TranslateService,
              @Inject('entity') protected entityValue: AssetInfo,
              @Inject('entitiesTableConfig') protected entitiesTableConfigValue: EntityTableConfig<AssetInfo>,
              public fb: UntypedFormBuilder,
              protected cd: ChangeDetectorRef,
              private sectionService: SectionService,
              private userRolePermission: UserRolePermissionService) {
    super(store, fb, entityValue, entitiesTableConfigValue, cd);
  }

  ngOnInit() {
    this.assetScope = this.entitiesTableConfig.componentsData.assetScope;
    super.ngOnInit();
    this.reloadSectionOptions(this.getCustomerIdValue(this.entityForm?.get('customerId')?.value || this.entity?.customerId?.id));
    this.customerSubscription = this.entityForm.get('customerId')?.valueChanges.subscribe((customerValue) => {
      this.reloadSectionOptions(this.getCustomerIdValue(customerValue));
    });
  }

  ngOnDestroy(): void {
    this.sectionOptionsSubscription?.unsubscribe();
    this.customerSubscription?.unsubscribe();
    super.ngOnDestroy();
  }

  hideDelete() {
    if (this.entitiesTableConfig) {
      return !this.entitiesTableConfig.deleteEnabled(this.entity);
    } else {
      return false;
    }
  }

  isAssignedToCustomer(entity: AssetInfo): boolean {
    return entity && entity.customerId && entity.customerId.id !== NULL_UUID;
  }

  buildForm(entity: AssetInfo): UntypedFormGroup {
    return this.fb.group(
      {
        name: [entity ? entity.name : '', [Validators.required, Validators.maxLength(255)]],
        assetProfileId: [entity ? entity.assetProfileId : null, [Validators.required]],
        label: [entity ? entity.label : '', Validators.maxLength(255)],
        customerId: [entity ? entity.customerId : ''],
        sectionIds: [entity?.sectionIds?.map(sectionId => sectionId.id) || []],
        additionalInfo: this.fb.group(
          {
            description: [entity && entity.additionalInfo ? entity.additionalInfo.description : ''],
          }
        )
      }
    );
  }

  updateForm(entity: AssetInfo) {
    this.entityForm.patchValue({name: entity.name});
    this.entityForm.patchValue({assetProfileId: entity.assetProfileId});
    this.entityForm.patchValue({label: entity.label});
    this.entityForm.patchValue({customerId: entity.customerId});
    this.entityForm.patchValue({sectionIds: entity.sectionIds?.map(sectionId => sectionId.id) || []});
    this.entityForm.patchValue({additionalInfo: {description: entity.additionalInfo ? entity.additionalInfo.description : ''}});
    this.reloadSectionOptions(this.getCustomerIdValue(entity.customerId?.id || entity.customerId));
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

  canManageSections(): boolean {
    return this.userRolePermission.hasCapability(UserRoleCapability.MANAGE_SECTIONS);
  }

  private reloadSectionOptions(customerId: string): void {
    this.sectionOptionsSubscription?.unsubscribe();
    this.selectedCustomerId = customerId;
    if (!customerId || customerId === NULL_UUID) {
      this.sections = [];
      this.sectionOptions = [];
      this.entityForm.get('sectionIds')?.patchValue([], {emitEvent: false});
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

  private updateSectionControlState(): void {
    const sectionControl = this.entityForm?.get('sectionIds');
    if (!sectionControl) {
      return;
    }
    const canSelectSection = this.isEdit
      && this.canManageSections()
      && this.assetScope !== 'edge'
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


  onAssetIdCopied($event) {
    this.store.dispatch(new ActionNotificationShow(
      {
        message: this.translate.instant('asset.idCopiedMessage'),
        type: 'success',
        duration: 750,
        verticalPosition: 'bottom',
        horizontalPosition: 'right'
      }));
  }

  onAssetProfileUpdated() {
    this.entitiesTableConfig.updateData(false, false);
  }
}
