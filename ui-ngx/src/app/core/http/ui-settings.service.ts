// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { defaultHttpOptions } from '@core/http/http-utils';
import { Observable, of } from 'rxjs';
import { catchError, map, publishReplay, refCount, shareReplay, startWith, timeout } from 'rxjs/operators';
import { DEFAULT_BRANDING, resolveBranding } from './ui-branding';

@Injectable({
  providedIn: 'root'
})
export class UiSettingsService {

  private helpBaseUrlObservable: Observable<string>;

  readonly branding$ = this.http.get<unknown>('/api/noauth/uiSettings/branding', defaultHttpOptions(true, true)).pipe(
    timeout(5000),
    map(resolveBranding),
    catchError(() => of(DEFAULT_BRANDING)),
    startWith(DEFAULT_BRANDING),
    shareReplay(1)
  );

  constructor(
    private http: HttpClient
  ) { }

  public getHelpBaseUrl(): Observable<string> {
    if (!this.helpBaseUrlObservable) {
      this.helpBaseUrlObservable = this.http.get('/api/uiSettings/helpBaseUrl', {responseType: 'text', ...defaultHttpOptions(true)}).pipe(
        publishReplay(1),
        refCount()
      );
    }
    return this.helpBaseUrlObservable;
  }
}
