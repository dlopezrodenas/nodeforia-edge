// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { createDefaultHttpOptions, defaultHttpOptionsFromConfig, RequestConfig } from './http-utils';
import { PageData } from '@shared/models/page/page-data';
import { PageLink } from '@shared/models/page/page-link';
import { Section } from '@shared/models/section.model';
import { SaveEntityParams } from '@shared/models/entity.models';

@Injectable({
  providedIn: 'root'
})
export class SectionService {

  constructor(private http: HttpClient) {}

  public getCustomerSections(customerId: string, pageLink: PageLink, config?: RequestConfig): Observable<PageData<Section>> {
    return this.http.get<PageData<Section>>(`/api/customer/${customerId}/sections${pageLink.toQuery()}`,
      defaultHttpOptionsFromConfig(config));
  }

  public getCustomerSectionsTree(customerId: string, config?: RequestConfig): Observable<Array<Section>> {
    return this.http.get<Array<Section>>(`/api/customer/${customerId}/sections/tree`, defaultHttpOptionsFromConfig(config));
  }

  public getSection(sectionId: string, config?: RequestConfig): Observable<Section> {
    return this.http.get<Section>(`/api/section/${sectionId}`, defaultHttpOptionsFromConfig(config));
  }

  public saveSection(section: Section, config?: RequestConfig): Observable<Section>;
  public saveSection(section: Section, saveParams: SaveEntityParams, config?: RequestConfig): Observable<Section>;
  public saveSection(section: Section, saveParamsOrConfig?: SaveEntityParams | RequestConfig, config?: RequestConfig): Observable<Section> {
    return this.http.post<Section>('/api/section', section, createDefaultHttpOptions(saveParamsOrConfig, config));
  }

  public deleteSection(sectionId: string, config?: RequestConfig): Observable<void> {
    return this.http.delete<void>(`/api/section/${sectionId}`, defaultHttpOptionsFromConfig(config));
  }
}
