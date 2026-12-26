// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
import { ChangeDetectorRef, Component, DestroyRef, Inject } from '@angular/core';
import { Store } from '@ngrx/store';
import { AppState } from '@core/core.state';
import { EntityComponent } from '../../components/entity/entity.component';
import { UntypedFormBuilder, UntypedFormGroup, Validators } from '@angular/forms';
import {
  createDeviceConfiguration,
  createDeviceTransportConfiguration, DeviceCredentials,
  DeviceData,
  DeviceInfo,
  DeviceProfileInfo,
  DeviceProfileType,
  DeviceTransportType
} from '@shared/models/device.models';
import { EntityType } from '@shared/models/entity-type.models';
import { NULL_UUID } from '@shared/models/id/has-uuid';
import { ActionNotificationShow } from '@core/notification/notification.actions';
import { TranslateService } from '@ngx-translate/core';
import { EntityTableConfig } from '@home/models/entity/entities-table-config.models';
import { Subject, Subscription } from 'rxjs';
import { OtaUpdateType } from '@shared/models/ota-package.models';
import { distinctUntilChanged } from 'rxjs/operators';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { SectionService } from '@core/http/section.service';
import { buildSectionSelectOptions, collectSectionSelectionConflicts, Section } from '@shared/models/section.model';
import { UserRolePermissionService } from '@core/auth/user-role-permission.service';
import { UserRoleCapability } from '@shared/models/user-role-capability.enum';

@Component({
    selector: 'tb-device',
    templateUrl: './device.component.html',
    styleUrls: ['./device.component.scss'],
    standalone: false
})
export class DeviceComponent extends EntityComponent<DeviceInfo> {

  entityType = EntityType;

  deviceCredentials$: Subject<DeviceCredentials>;

  deviceScope: 'tenant' | 'customer' | 'customer_user' | 'edge' | 'edge_customer_user';

  otaUpdateType = OtaUpdateType;

  sectionOptions: Array<{ value: string; label: string }> = [];
  private sections: Section[] = [];
  private sectionOptionsSubscription?: Subscription;
  private selectedCustomerId: string;

  constructor(protected store: Store<AppState>,
              protected translate: TranslateService,
              @Inject('entity') protected entityValue: DeviceInfo,
              @Inject('entitiesTableConfig') protected entitiesTableConfigValue: EntityTableConfig<DeviceInfo>,
              public fb: UntypedFormBuilder,
              protected cd: ChangeDetectorRef,
              private destroyRef: DestroyRef,
              private sectionService: SectionService,
              private userRolePermission: UserRolePermissionService) {
    super(store, fb, entityValue, entitiesTableConfigValue, cd);
  }

  ngOnInit() {
    this.deviceScope = this.entitiesTableConfig.componentsData.deviceScope;
    this.deviceCredentials$ = this.entitiesTableConfigValue.componentsData.deviceCredentials$;
    super.ngOnInit();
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

  isAssignedToCustomer(entity: DeviceInfo): boolean {
    return entity && entity.customerId && entity.customerId.id !== NULL_UUID;
  }

  buildForm(entity: DeviceInfo): UntypedFormGroup {
    const form = this.fb.group(
      {
        name: [entity ? entity.name : '', [Validators.required, Validators.maxLength(255)]],
        deviceProfileId: [entity ? entity.deviceProfileId : null, [Validators.required]],
        firmwareId: [entity ? entity.firmwareId : null],
        softwareId: [entity ? entity.softwareId : null],
        label: [entity ? entity.label : '', [Validators.maxLength(255)]],
        sectionIds: [entity?.sectionIds?.map(sectionId => sectionId.id) || []],
        deviceData: [entity ? entity.deviceData : null, [Validators.required]],
        additionalInfo: this.fb.group(
          {
            gateway: [entity && entity.additionalInfo ? entity.additionalInfo.gateway : false],
            overwriteActivityTime: [entity && entity.additionalInfo ? entity.additionalInfo.overwriteActivityTime : false],
            description: [entity && entity.additionalInfo ? entity.additionalInfo.description : ''],
          }
        )
      }
    );
    form.get('deviceProfileId').valueChanges.pipe(
      distinctUntilChanged((prev, curr) => prev?.id === curr?.id),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(profileId => {
      if (profileId && this.isEdit) {
        this.entityForm.patchValue({
          firmwareId: null,
          softwareId: null
        }, {emitEvent: false});
      }
    });
    return form;
  }

  updateForm(entity: DeviceInfo) {
    this.entityForm.patchValue({
      name: entity.name,
      deviceProfileId: entity.deviceProfileId,
      firmwareId: entity.firmwareId,
      softwareId: entity.softwareId,
      label: entity.label,
      sectionIds: entity.sectionIds?.map(sectionId => sectionId.id) || [],
      deviceData: entity.deviceData,
      additionalInfo: {
        gateway: entity.additionalInfo ? entity.additionalInfo.gateway : false,
        overwriteActivityTime: entity.additionalInfo ? entity.additionalInfo.overwriteActivityTime : false,
        description: entity.additionalInfo ? entity.additionalInfo.description : ''
      }
    });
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

  canManageSections(): boolean {
    return this.userRolePermission.hasCapability(UserRoleCapability.MANAGE_SECTIONS);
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

  private updateSectionControlState(): void {
    const sectionControl = this.entityForm?.get('sectionIds');
    if (!sectionControl) {
      return;
    }
    const canSelectSection = this.isEdit
      && this.canManageSections()
      && this.deviceScope !== 'edge_customer_user'
      && this.deviceScope !== 'edge'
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


  onDeviceIdCopied($event) {
    this.store.dispatch(new ActionNotificationShow(
      {
        message: this.translate.instant('device.idCopiedMessage'),
        type: 'success',
        duration: 750,
        verticalPosition: 'bottom',
        horizontalPosition: 'right'
      }));
  }

  onDeviceProfileUpdated() {
    this.entitiesTableConfig.updateData(false, false);
  }

  onDeviceProfileChanged(deviceProfile: DeviceProfileInfo) {
    if (deviceProfile && this.isEdit) {
      const deviceProfileType: DeviceProfileType = deviceProfile.type;
      const deviceTransportType: DeviceTransportType = deviceProfile.transportType;
      let deviceData: DeviceData = this.entityForm.getRawValue().deviceData;
      if (!deviceData) {
        deviceData = {
          configuration: createDeviceConfiguration(deviceProfileType),
          transportConfiguration: createDeviceTransportConfiguration(deviceTransportType)
        };
        this.entityForm.patchValue({deviceData});
        this.entityForm.markAsDirty();
      } else {
        let changed = false;
        if (deviceData.configuration.type !== deviceProfileType) {
          deviceData.configuration = createDeviceConfiguration(deviceProfileType);
          changed = true;
        }
        if (deviceData.transportConfiguration.type !== deviceTransportType) {
          deviceData.transportConfiguration = createDeviceTransportConfiguration(deviceTransportType);
          changed = true;
        }
        if (changed) {
          this.entityForm.patchValue({deviceData});
          this.entityForm.markAsDirty();
        }
      }
    }
  }
}
