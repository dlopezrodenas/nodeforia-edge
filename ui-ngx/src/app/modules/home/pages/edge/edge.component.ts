// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
import { ChangeDetectorRef, Component, Inject } from '@angular/core';
import { Store } from '@ngrx/store';
import { AppState } from '@core/core.state';
import { EntityComponent } from '@home/components/entity/entity.component';
import { UntypedFormBuilder, UntypedFormGroup, Validators } from '@angular/forms';
import { EntityType } from '@shared/models/entity-type.models';
import { EdgeInfo } from '@shared/models/edge.models';
import { TranslateService } from '@ngx-translate/core';
import { NULL_UUID } from '@shared/models/id/has-uuid';
import { ActionNotificationShow } from '@core/notification/notification.actions';
import { generateSecret, guid } from '@core/utils';
import { EntityTableConfig } from '@home/models/entity/entities-table-config.models';
import { EdgeService } from '@core/http/edge.service';
import { SectionService } from '@core/http/section.service';
import { buildSectionSelectOptions, Section } from '@shared/models/section.model';
import { Subscription } from 'rxjs';

@Component({
    selector: 'tb-edge',
    templateUrl: './edge.component.html',
    styleUrls: ['./edge.component.scss'],
    standalone: false
})
export class EdgeComponent extends EntityComponent<EdgeInfo> {

  entityType = EntityType;

  edgeScope: 'tenant' | 'customer' | 'customer_user';
  upgradeAvailable: boolean = false;
  sectionOptions: Array<{ value: string | null; label: string }> = [];
  private sectionOptionsSubscription?: Subscription;

  constructor(protected store: Store<AppState>,
              protected translate: TranslateService,
              private edgeService: EdgeService,
              private sectionService: SectionService,
              @Inject('entity') protected entityValue: EdgeInfo,
              @Inject('entitiesTableConfig') protected entitiesTableConfigValue: EntityTableConfig<EdgeInfo>,
              public fb: UntypedFormBuilder,
              protected cd: ChangeDetectorRef) {
    super(store, fb, entityValue, entitiesTableConfigValue, cd);
  }

  ngOnInit() {
    this.edgeScope = this.entitiesTableConfig.componentsData.edgeScope;
    super.ngOnInit();
    this.reloadSectionOptions(this.entity);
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

  isAssignedToCustomer(entity: EdgeInfo): boolean {
    return entity && entity.customerId && entity.customerId.id !== NULL_UUID;
  }

  buildForm(entity: EdgeInfo): UntypedFormGroup {
    const form = this.fb.group(
      {
        name: [entity ? entity.name : '', [Validators.required, Validators.maxLength(255)]],
        type: [entity?.type ? entity.type : 'default', [Validators.required, Validators.maxLength(255)]],
        label: [entity ? entity.label : '', Validators.maxLength(255)],
        sectionId: [entity?.sectionId?.id || null],
        routingKey: this.fb.control({value: entity ? entity.routingKey : null, disabled: true}),
        secret: this.fb.control({value: entity ? entity.secret : null, disabled: true}),
        additionalInfo: this.fb.group(
          {
            description: [entity && entity.additionalInfo ? entity.additionalInfo.description : '']
          }
        )
      }
    );
    this.generateRoutingKeyAndSecret(entity, form);
    return form;
  }

  updateForm(entity: EdgeInfo) {
    this.entityForm.patchValue({
      name: entity.name,
      type: entity.type,
      label: entity.label,
      sectionId: entity.sectionId?.id || null,
      routingKey: entity.routingKey,
      secret: entity.secret,
      additionalInfo: {
        description: entity.additionalInfo ? entity.additionalInfo.description : ''
      }
    });
    this.generateRoutingKeyAndSecret(entity, this.entityForm);
    this.edgeService.isEdgeUpgradeAvailable(this.entity.id.id)
      .subscribe(isUpgradeAvailable => {
          this.upgradeAvailable = isUpgradeAvailable;
      });
    this.reloadSectionOptions(entity);
    this.updateSectionControlState();
  }

  updateFormState() {
    super.updateFormState();
    this.entityForm.get('routingKey').disable({emitEvent: false});
    this.entityForm.get('secret').disable({emitEvent: false});
    this.updateSectionControlState();
  }

  prepareFormValue(formValue: any): any {
    const value = super.prepareFormValue(formValue);
    value.sectionId = value.sectionId ? {id: value.sectionId} : null;
    return value;
  }

  onEdgeIdCopied($event) {
    this.store.dispatch(new ActionNotificationShow(
      {
        message: this.translate.instant('edge.id-copied-message'),
        type: 'success',
        duration: 750,
        verticalPosition: 'bottom',
        horizontalPosition: 'right'
      }));
  }

  onEdgeInfoCopied(type: string) {
    const message = type === 'key' ? 'edge.edge-key-copied-message'
      : 'edge.edge-secret-copied-message';
    this.store.dispatch(new ActionNotificationShow(
      {
        message: this.translate.instant(message),
        type: 'success',
        duration: 750,
        verticalPosition: 'bottom',
        horizontalPosition: 'right'
      }));
  }

  private generateRoutingKeyAndSecret(entity: EdgeInfo, form: UntypedFormGroup) {
    if (entity && !entity.id) {
      form.get('routingKey').patchValue(guid(), {emitEvent: false});
      form.get('secret').patchValue(generateSecret(20), {emitEvent: false});
    }
  }

  private reloadSectionOptions(edge: EdgeInfo): void {
    this.sectionOptionsSubscription?.unsubscribe();
    const customerId = edge?.customerId?.id;
    if (!customerId || customerId === NULL_UUID) {
      this.sectionOptions = [];
      this.entityForm.get('sectionId').patchValue(null, {emitEvent: false});
      this.updateSectionControlState();
      return;
    }
    this.sectionOptionsSubscription = this.sectionService.getCustomerSectionsTree(customerId).subscribe((sections) => {
      const options = buildSectionSelectOptions(sections, undefined, this.translate.instant('section.root-section'));
      this.sectionOptions = options.map((option) => ({value: option.value, label: option.label}));
      const selectedSectionId = this.entityForm.get('sectionId').value;
      if (selectedSectionId && !this.sectionOptions.some((option) => option.value === selectedSectionId)) {
        this.entityForm.get('sectionId').patchValue(null, {emitEvent: false});
      }
      this.updateSectionControlState();
      this.cd.markForCheck();
    });
  }

  private updateSectionControlState(): void {
    const sectionControl = this.entityForm?.get('sectionId');
    if (!sectionControl) {
      return;
    }
    const canSelectSection = this.isEdit && this.isAssignedToCustomer(this.entity) && !this.entity?.customerIsPublic;
    if (canSelectSection) {
      sectionControl.enable({emitEvent: false});
    } else {
      sectionControl.disable({emitEvent: false});
    }
  }
}
