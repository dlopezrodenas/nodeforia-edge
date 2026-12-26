// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
import { Injectable } from '@angular/core';
import { Store } from '@ngrx/store';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { AppState } from '@core/core.state';
import { getCurrentAuthUser, selectAuthUser } from '@core/auth/auth.selectors';
import { AuthUser } from '@shared/models/user.model';
import { UserRole } from '@shared/models/user-role.enum';
import { UserRoleCapability } from '@shared/models/user-role-capability.enum';
import {
  hasAllUserRoleCapabilities,
  hasAnyUserRoleCapability,
  hasUserRoleCapability,
  resolveUserRole
} from '@shared/models/user-role-permissions';

@Injectable({ providedIn: 'root' })
export class UserRolePermissionService {

  readonly authUser$ = this.store.select(selectAuthUser);

  constructor(private store: Store<AppState>) {}

  resolveUserRole(authUser: AuthUser | null = this.currentAuthUser()): UserRole | undefined {
    return resolveUserRole(authUser);
  }

  hasCapability(capability: UserRoleCapability, authUser: AuthUser | null = this.currentAuthUser()): boolean {
    return hasUserRoleCapability(authUser, capability);
  }

  hasAnyCapability(requiredCapabilities: readonly UserRoleCapability[],
                   authUser: AuthUser | null = this.currentAuthUser()): boolean {
    return hasAnyUserRoleCapability(authUser, requiredCapabilities);
  }

  hasAllCapabilities(requiredCapabilities: readonly UserRoleCapability[],
                    authUser: AuthUser | null = this.currentAuthUser()): boolean {
    return hasAllUserRoleCapabilities(authUser, requiredCapabilities);
  }

  hasCapabilities$(requiredCapabilities: readonly UserRoleCapability[], policy: 'all' | 'any' = 'all'): Observable<boolean> {
    return this.authUser$.pipe(
      map(authUser => policy === 'any' ?
        hasAnyUserRoleCapability(authUser, requiredCapabilities) :
        hasAllUserRoleCapabilities(authUser, requiredCapabilities))
    );
  }

  private currentAuthUser(): AuthUser | null {
    return getCurrentAuthUser(this.store) || null;
  }
}
