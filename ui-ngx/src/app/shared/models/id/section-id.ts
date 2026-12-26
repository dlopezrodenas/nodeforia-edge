// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
import { EntityId } from './entity-id';
import { EntityType } from '@shared/models/entity-type.models';

export class SectionId implements EntityId {
  entityType = EntityType.SECTION;
  id: string;

  constructor(id: string) {
    this.id = id;
  }
}
