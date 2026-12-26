// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
import { ChangeDetectorRef, Component, Inject } from '@angular/core';
import { UntypedFormBuilder, UntypedFormGroup, Validators } from '@angular/forms';
import { Store } from '@ngrx/store';
import { AppState } from '@core/core.state';
import { EntityComponent } from '@home/components/entity/entity.component';
import { EntityTableConfig } from '@home/models/entity/entities-table-config.models';
import { TranslateService } from '@ngx-translate/core';
import { Section, SectionSelectOption, buildSectionSelectOptions } from '@shared/models/section.model';
import { SectionService } from '@core/http/section.service';
import { EntityType } from '@shared/models/entity-type.models';

@Component({
  selector: 'nf-section',
  templateUrl: './section.component.html',
  styleUrls: ['./section.component.scss'],
  standalone: false
})
export class SectionComponent extends EntityComponent<Section> {

  parentOptions: SectionSelectOption[] = [];

  constructor(protected store: Store<AppState>,
              protected translate: TranslateService,
              @Inject('entity') protected entityValue: Section,
              @Inject('entitiesTableConfig') protected entitiesTableConfigValue: EntityTableConfig<Section>,
              protected fb: UntypedFormBuilder,
              protected cd: ChangeDetectorRef,
              private sectionService: SectionService) {
    super(store, fb, entityValue, entitiesTableConfigValue, cd);
  }

  override ngOnInit(): void {
    this.loadParentOptions();
    super.ngOnInit();
  }

  hideDelete(): boolean {
    if (this.entitiesTableConfig) {
      return !this.entitiesTableConfig.deleteEnabled(this.entity);
    }
    return false;
  }

  buildForm(entity: Section): UntypedFormGroup {
    const preferredParentSectionId = this.entitiesTableConfig.componentsData?.preferredParentSectionId || null;
    this.entitiesTableConfig.componentsData.preferredParentSectionId = null;
    return this.fb.group({
      name: [entity?.name || '', [Validators.required, Validators.maxLength(255)]],
      parentSectionId: [entity?.parentSectionId?.id || preferredParentSectionId],
      additionalInfo: this.fb.group({
        description: [entity?.additionalInfo?.description || '']
      })
    });
  }

  updateForm(entity: Section): void {
    this.entityForm.patchValue({
      name: entity?.name || '',
      parentSectionId: entity?.parentSectionId?.id || null,
      additionalInfo: {
        description: entity?.additionalInfo?.description || ''
      }
    }, { emitEvent: false });
    this.loadParentOptions();
  }

  override entityFormValue(): any {
    const formValue = super.entityFormValue();
    const customerId = this.entitiesTableConfig.componentsData.customerId;
    return {
      ...this.entity,
      ...formValue,
      customerId: this.entity?.customerId || { id: customerId, entityType: EntityType.CUSTOMER },
      parentSectionId: formValue.parentSectionId ? { id: formValue.parentSectionId, entityType: EntityType.SECTION } : null
    };
  }

  private loadParentOptions(): void {
    const customerId = this.entitiesTableConfig.componentsData?.customerId;
    if (!customerId) {
      return;
    }
    this.sectionService.getCustomerSectionsTree(customerId).subscribe((sections) => {
      this.parentOptions = buildSectionSelectOptions(
        sections,
        this.entity?.id?.id,
        this.translate.instant('section.root-section')
      );
      this.cd.markForCheck();
    });
  }
}
