// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { SharedModule } from '@shared/shared.module';
import { CustomerComponent } from '@modules/home/pages/customer/customer.component';
import { CustomerRoutingModule } from './customer-routing.module';
import { HomeComponentsModule } from '@modules/home/components/home-components.module';
import { CustomerTabsComponent } from '@home/pages/customer/customer-tabs.component';
import { CustomerSectionHierarchyComponent } from '@home/pages/customer/customer-section-hierarchy.component';
import { CustomerSectionsManagerComponent } from '@home/pages/customer/customer-sections-manager.component';
import { SectionComponent } from '@home/pages/customer/section.component';
import { SectionTabsComponent } from '@home/pages/customer/section-tabs.component';
import { SectionsTableConfigResolver } from '@home/pages/customer/sections-table-config.resolver';

@NgModule({
  declarations: [
    CustomerComponent,
    CustomerTabsComponent,
    CustomerSectionHierarchyComponent,
    CustomerSectionsManagerComponent,
    SectionComponent,
    SectionTabsComponent
  ],
  imports: [
    CommonModule,
    SharedModule,
    HomeComponentsModule,
    CustomerRoutingModule
  ],
  providers: [
    SectionsTableConfigResolver
  ]
})
export class CustomerModule { }
