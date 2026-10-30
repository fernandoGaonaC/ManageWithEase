import { Component, inject } from '@angular/core';
import { DatePipe } from '@angular/common';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { Soporte } from './soporte.model';
import { Talento } from '../talentos/talento.model';

export type SoporteEventAction = 'edit' | 'delete';

export interface SoporteEventData {
  soporte: Soporte;
  talento: Talento | null;
}

@Component({
  selector: 'app-soporte-event-dialog',
  imports: [DatePipe, MatDialogModule, MatIconModule],
  templateUrl: './soporte-event-dialog.html',
})
export class SoporteEventDialog {
  private readonly ref = inject(MatDialogRef<SoporteEventDialog, SoporteEventAction | null>);
  readonly data = inject<SoporteEventData>(MAT_DIALOG_DATA);

  edit(): void {
    this.ref.close('edit');
  }

  remove(): void {
    this.ref.close('delete');
  }

  close(): void {
    this.ref.close(null);
  }
}
