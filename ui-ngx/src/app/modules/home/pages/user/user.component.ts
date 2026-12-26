// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
import { ChangeDetectorRef, Component, Inject, Optional } from '@angular/core';
import { select, Store } from '@ngrx/store';
import { AppState } from '@core/core.state';
import { EntityComponent } from '../../components/entity/entity.component';
import { UntypedFormBuilder, UntypedFormGroup, Validators } from '@angular/forms';
import { User } from '@shared/models/user.model';
import { selectAuth } from '@core/auth/auth.selectors';
import { map } from 'rxjs/operators';
import { Authority } from '@shared/models/authority.enum';
import { isDefinedAndNotNull, validateEmail } from '@core/utils';
import { EntityTableConfig } from '@home/models/entity/entities-table-config.models';
import { ActionNotificationShow } from '@app/core/notification/notification.actions';
import { TranslateService } from '@ngx-translate/core';
import { environment as env } from '@env/environment';
import { UnitSystems } from '@shared/models/unit.models';
import { UserRole } from '@shared/models/user-role.enum';
import { SectionService } from '@core/http/section.service';
import { buildSectionSelectOptions, collectSectionSelectionConflicts, Section } from '@shared/models/section.model';
import { NULL_UUID } from '@shared/models/id/has-uuid';
import { Subscription } from 'rxjs';
import { UserRolePermissionService } from '@core/auth/user-role-permission.service';
import { UserRoleCapability } from '@shared/models/user-role-capability.enum';

@Component({
    selector: 'tb-user',
    templateUrl: './user.component.html',
    styleUrls: ['./user.component.scss'],
    standalone: false
})
export class UserComponent extends EntityComponent<User>{

  authority = Authority;
  userRole = UserRole;
  tenantRoles = [UserRole.TENANT_ADMIN, UserRole.TENANT_CONFIGURATOR];
  customerRoles = [UserRole.CUSTOMER_ADMIN, UserRole.CUSTOMER_CONFIGURATOR, UserRole.CUSTOMER_OPERATOR, UserRole.CUSTOMER_VIEWER];
  languageList = env.supportedLangs;
  UnitSystems = UnitSystems;
  sectionOptions: Array<{ value: string; label: string }> = [];
  private sections: Section[] = [];
  private selectedCustomerId: string;
  private sectionOptionsSubscription?: Subscription;

  loginAsUserEnabled$ = this.store.pipe(
    select(selectAuth),
    map((auth) => auth.userTokenAccessEnabled)
  );

  constructor(protected store: Store<AppState>,
              @Optional() @Inject('entity') protected entityValue: User,
              @Optional() @Inject('entitiesTableConfig') protected entitiesTableConfigValue: EntityTableConfig<User>,
              private sectionService: SectionService,
              private userRolePermission: UserRolePermissionService,
              public fb: UntypedFormBuilder,
              protected cd: ChangeDetectorRef,
              protected translate: TranslateService) {
    super(store, fb, entityValue, entitiesTableConfigValue, cd);
  }

  hideDelete() {
    if (this.entitiesTableConfig) {
      return !this.entitiesTableConfig.deleteEnabled(this.entity);
    } else {
      return false;
    }
  }

  isUserCredentialsEnabled(): boolean {
      return this.entity?.additionalInfo?.userCredentialsEnabled === true;
  }

  isUserActivated(): boolean {
    return this.entity?.additionalInfo?.userActivated === true;
  }

  ngOnInit() {
    super.ngOnInit();
    this.reloadSectionOptions(this.entity?.customerId?.id);
  }

  ngOnDestroy(): void {
    this.sectionOptionsSubscription?.unsubscribe();
    super.ngOnDestroy();
  }

  buildForm(entity: User): UntypedFormGroup {
    return this.fb.group(
      {
        email: [entity ? entity.email : '', [Validators.required, validateEmail]],
        userRole: [entity?.userRole || null],
        firstName: [entity ? entity.firstName : ''],
        lastName: [entity ? entity.lastName : ''],
        phone: [entity ? entity.phone : ''],
        sectionIds: [entity?.sectionIds?.map(sectionId => sectionId.id) || []],
        additionalInfo: this.fb.group(
          {
            description: [entity && entity.additionalInfo ? entity.additionalInfo.description : ''],
            lang: [entity && entity.additionalInfo ? entity.additionalInfo.lang : null],
            unitSystem: [entity && entity.additionalInfo ? entity.additionalInfo.unitSystem : null],
            defaultDashboardId: [entity && entity.additionalInfo ? entity.additionalInfo.defaultDashboardId : null],
            defaultDashboardFullscreen: [entity && entity.additionalInfo ? entity.additionalInfo.defaultDashboardFullscreen : false],
            homeDashboardId: [entity && entity.additionalInfo ? entity.additionalInfo.homeDashboardId : null],
            homeDashboardHideToolbar: [entity && entity.additionalInfo &&
            isDefinedAndNotNull(entity.additionalInfo.homeDashboardHideToolbar) ? entity.additionalInfo.homeDashboardHideToolbar : true]
          }
        )
      }
    );
  }

  updateForm(entity: User) {
    this.entityForm.patchValue({email: entity.email});
    this.entityForm.patchValue({userRole: entity.userRole || null});
    this.entityForm.patchValue({firstName: entity.firstName});
    this.entityForm.patchValue({lastName: entity.lastName});
    this.entityForm.patchValue({phone: entity.phone});
    this.entityForm.patchValue({sectionIds: entity.sectionIds?.map(sectionId => sectionId.id) || []});
    this.entityForm.patchValue({additionalInfo: {description: entity.additionalInfo ? entity.additionalInfo.description : ''}});
    this.entityForm.patchValue({additionalInfo:
        {lang: entity.additionalInfo ? entity.additionalInfo.lang : null}});
    this.entityForm.patchValue({additionalInfo:
        {unitSystem: entity.additionalInfo ? entity.additionalInfo.unitSystem : null}});
    this.entityForm.patchValue({additionalInfo:
        {defaultDashboardId: entity.additionalInfo ? entity.additionalInfo.defaultDashboardId : null}});
    this.entityForm.patchValue({additionalInfo:
        {defaultDashboardFullscreen: entity.additionalInfo ? entity.additionalInfo.defaultDashboardFullscreen : false}});
    this.entityForm.patchValue({additionalInfo:
        {homeDashboardId: entity.additionalInfo ? entity.additionalInfo.homeDashboardId : null}});
    this.entityForm.patchValue({additionalInfo:
        {homeDashboardHideToolbar: entity.additionalInfo &&
          isDefinedAndNotNull(entity.additionalInfo.homeDashboardHideToolbar) ? entity.additionalInfo.homeDashboardHideToolbar : true}});
    this.reloadSectionOptions(entity.customerId?.id);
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

  availableRoles(): UserRole[] {
    if (this.entity?.authority === Authority.TENANT_ADMIN) {
      return this.tenantRoles;
    }
    if (this.entity?.authority === Authority.CUSTOMER_USER) {
      return this.customerRoles;
    }
    return [];
  }

  showUserRoleSelect(): boolean {
    if (!this.isEdit || this.entity?.authority === Authority.SYS_ADMIN) {
      return false;
    }
    const capability = this.entity?.authority === Authority.TENANT_ADMIN ?
      UserRoleCapability.MANAGE_TENANT_USERS : UserRoleCapability.MANAGE_CUSTOMER_USERS;
    return this.userRolePermission.hasCapability(capability);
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

  private updateSectionControlState(): void {
    const sectionControl = this.entityForm?.get('sectionIds');
    if (!sectionControl) {
      return;
    }
    const canSelectSection = this.isEdit
      && this.selectedCustomerId
      && this.selectedCustomerId !== NULL_UUID
      && this.entity?.authority === Authority.CUSTOMER_USER
      && this.userRolePermission.hasCapability(UserRoleCapability.MANAGE_SECTIONS);
    if (canSelectSection) {
      sectionControl.enable({emitEvent: false});
    } else {
      sectionControl.disable({emitEvent: false});
    }
  }

  onUserIdCopied($event) {
    this.store.dispatch(new ActionNotificationShow(
      {
        message: this.translate.instant('user.idCopiedMessage'),
        type: 'success',
        duration: 750,
        verticalPosition: 'bottom',
        horizontalPosition: 'right'
      }
    ));
  }

}
