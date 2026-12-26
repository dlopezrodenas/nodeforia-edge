// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
import { Component, Inject, OnInit, SkipSelf } from '@angular/core';
import { ErrorStateMatcher } from '@angular/material/core';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { Store } from '@ngrx/store';
import { AppState } from '@core/core.state';
import { UntypedFormBuilder, UntypedFormControl, UntypedFormGroup, FormGroupDirective, NgForm } from '@angular/forms';
import { EntityType } from '@shared/models/entity-type.models';
import { DashboardService } from '@core/http/dashboard.service';
import { forkJoin, from, Observable, Subscription } from 'rxjs';
import { concatMap, switchMap, toArray } from 'rxjs/operators';
import { DialogComponent } from '@shared/components/dialog.component';
import { Router } from '@angular/router';
import { SectionService } from '@core/http/section.service';
import { buildSectionSelectOptions, collectSectionSelectionConflicts, Section, SectionSelectOption } from '@shared/models/section.model';
import { DashboardSectionAssignment } from '@shared/models/dashboard.models';

export type ManageDashboardCustomersActionType = 'assign' | 'manage' | 'unassign';

export interface ManageDashboardCustomersDialogData {
  actionType: ManageDashboardCustomersActionType;
  dashboardIds: Array<string>;
  assignedCustomersIds?: Array<string>;
  sectionAssignments?: Array<DashboardSectionAssignment>;
}

@Component({
    selector: 'tb-manage-dashboard-customers-dialog',
    templateUrl: './manage-dashboard-customers-dialog.component.html',
    providers: [{ provide: ErrorStateMatcher, useExisting: ManageDashboardCustomersDialogComponent }],
    styleUrls: [],
    standalone: false
})
export class ManageDashboardCustomersDialogComponent extends
  DialogComponent<ManageDashboardCustomersDialogComponent, boolean> implements OnInit, ErrorStateMatcher {

  dashboardCustomersFormGroup: UntypedFormGroup;

  submitted = false;

  entityType = EntityType;

  titleText: string;
  labelText: string;
  actionName: string;

  assignedCustomersIds: string[];
  customerSectionOptions: Record<string, SectionSelectOption[]> = {};
  customerSectionSelections: Record<string, string[]> = {};
  customerSectionConflicts: Record<string, Set<string>> = {};
  private customerSections: Record<string, Section[]> = {};
  private changedSectionCustomers = new Set<string>();
  private sectionLoads: Record<string, Subscription> = {};
  private subscriptions = new Subscription();

  constructor(protected store: Store<AppState>,
              protected router: Router,
              @Inject(MAT_DIALOG_DATA) public data: ManageDashboardCustomersDialogData,
              private dashboardService: DashboardService,
              private sectionService: SectionService,
              @SkipSelf() private errorStateMatcher: ErrorStateMatcher,
              public dialogRef: MatDialogRef<ManageDashboardCustomersDialogComponent, boolean>,
              public fb: UntypedFormBuilder) {
    super(store, router, dialogRef);

    this.assignedCustomersIds = data.assignedCustomersIds || [];
    switch (data.actionType) {
      case 'assign':
        this.titleText = 'dashboard.assign-to-customers';
        this.labelText = 'dashboard.assign-to-customers-text';
        this.actionName = 'action.assign';
        break;
      case 'manage':
        this.titleText = 'dashboard.manage-assigned-customers';
        this.labelText = 'dashboard.assigned-customers';
        this.actionName = 'action.update';
        break;
      case 'unassign':
        this.titleText = 'dashboard.unassign-from-customers';
        this.labelText = 'dashboard.unassign-from-customers-text';
        this.actionName = 'action.unassign';
        break;
    }
  }

  ngOnInit(): void {
    this.dashboardCustomersFormGroup = this.fb.group({
      assignedCustomerIds: [[...this.assignedCustomersIds]]
    });
    if (this.supportsSectionAssignments()) {
      this.subscriptions.add(this.dashboardCustomersFormGroup.get('assignedCustomerIds').valueChanges
        .subscribe((customerIds: string[]) => this.loadCustomerSections(customerIds || [])));
      this.loadCustomerSections(this.assignedCustomersIds);
    }
  }

  ngOnDestroy(): void {
    this.subscriptions.unsubscribe();
    Object.values(this.sectionLoads).forEach(subscription => subscription.unsubscribe());
    super.ngOnDestroy();
  }

  onSectionsChanged(customerId: string): void {
    this.updateConflicts(customerId);
    this.changedSectionCustomers.add(customerId);
    this.dashboardCustomersFormGroup.markAsDirty();
  }

  private updateConflicts(customerId: string): void {
    this.customerSectionConflicts[customerId] = collectSectionSelectionConflicts(
      this.customerSectionSelections[customerId], this.customerSections[customerId]);
  }

  isErrorState(control: UntypedFormControl | null, form: FormGroupDirective | NgForm | null): boolean {
    const originalErrorState = this.errorStateMatcher.isErrorState(control, form);
    const customErrorState = !!(control && control.invalid && this.submitted);
    return originalErrorState || customErrorState;
  }

  cancel(): void {
    this.dialogRef.close(false);
  }

  submit(): void {
    this.submitted = true;
    const customerIds: Array<string> = this.dashboardCustomersFormGroup.get('assignedCustomerIds').value;
    const tasks: Observable<any>[] = [];

    this.data.dashboardIds.forEach(
      (dashboardId) => {
        tasks.push(this.getManageDashboardCustomersTask(dashboardId, customerIds).pipe(
          switchMap(() => from(this.supportsSectionAssignments()
            ? customerIds.filter(id => this.changedSectionCustomers.has(id)) : []).pipe(
            concatMap(customerId => this.dashboardService.updateDashboardCustomerSections(
              dashboardId, customerId, this.customerSectionSelections[customerId] || [])),
            toArray()
          ))
        ));
      }
    );
    forkJoin(tasks).subscribe(
      () => {
        this.dialogRef.close(true);
      }
    );
  }

  private getManageDashboardCustomersTask(dashboardId: string, customerIds: Array<string>): Observable<any> {
    switch (this.data.actionType) {
      case 'assign':
        return this.dashboardService.addDashboardCustomers(dashboardId, customerIds);
      case 'manage':
        return this.dashboardService.updateDashboardCustomers(dashboardId, customerIds);
      case 'unassign':
        return this.dashboardService.removeDashboardCustomers(dashboardId, customerIds);
    }
  }

  private loadCustomerSections(customerIds: string[]): void {
    const selectedCustomerIds = new Set(customerIds);
    Object.keys(this.customerSectionSelections).forEach((customerId) => {
      if (!selectedCustomerIds.has(customerId)) {
        delete this.customerSectionOptions[customerId];
        delete this.customerSectionConflicts[customerId];
        delete this.customerSections[customerId];
        delete this.customerSectionSelections[customerId];
        this.changedSectionCustomers.delete(customerId);
        this.sectionLoads[customerId]?.unsubscribe();
        delete this.sectionLoads[customerId];
      }
    });
    customerIds.filter((customerId) => !this.customerSectionSelections[customerId]).forEach((customerId) => {
      this.customerSectionSelections[customerId] = this.data.sectionAssignments
        ?.find((assignment) => assignment.customerId?.id === customerId)?.sectionIds?.map((sectionId) => sectionId.id) || [];
      this.sectionLoads[customerId] = this.sectionService.getCustomerSectionsTree(customerId).subscribe((sections) => {
        this.customerSections[customerId] = sections;
        this.updateConflicts(customerId);
        this.customerSectionOptions[customerId] = buildSectionSelectOptions(sections);
      });
    });
  }

  supportsSectionAssignments(): boolean {
    return this.data.actionType === 'assign' || this.data.actionType === 'manage';
  }
}
