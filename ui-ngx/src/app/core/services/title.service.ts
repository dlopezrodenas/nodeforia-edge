// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
import { Title } from '@angular/platform-browser';
import { Injectable } from '@angular/core';
import { ActivatedRouteSnapshot } from '@angular/router';
import { TranslateService } from '@ngx-translate/core';
import { combineLatest, of, Subscription } from 'rxjs';
import { UiSettingsService } from '@core/http/ui-settings.service';

@Injectable({
  providedIn: 'root'
})
export class TitleService {
  private titleSubscription: Subscription;

  constructor(
    private translate: TranslateService,
    private title: Title,
    private uiSettings: UiSettingsService
  ) {}

  setTitle(
    snapshot: ActivatedRouteSnapshot,
    lazyTranslate?: TranslateService
  ) {
    let lastChild = snapshot;
    while (lastChild.children.length) {
      lastChild = lastChild.children[0];
    }
    const { title } = lastChild.data;
    const translate = lazyTranslate || this.translate;
    this.titleSubscription?.unsubscribe();
    this.titleSubscription = combineLatest([
      this.uiSettings.branding$,
      title ? translate.get(title) : of('')
    ]).subscribe(([branding, translatedTitle]) => {
      this.title.setTitle(translatedTitle && translatedTitle !== title
        ? `${branding.htmlTitle} | ${translatedTitle}`
        : branding.htmlTitle);
    });
  }
}
