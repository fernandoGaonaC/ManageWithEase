import { Component, inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';

export interface ConfirmDialogData {
  title: string;
  message: string;
  confirmText?: string;
  cancelText?: string;
}

@Component({
  selector: 'app-confirm-dialog',
  imports: [MatDialogModule],
  template: `
    <div class="confirm">
      <h2 class="confirm-title">{{ data.title }}</h2>
      <p class="confirm-message">{{ data.message }}</p>
      <div class="confirm-actions">
        <button type="button" class="btn btn-secondary" (click)="close(false)">
          {{ data.cancelText ?? 'Cancelar' }}
        </button>
        <button type="button" class="btn btn-danger" (click)="close(true)">
          {{ data.confirmText ?? 'Eliminar' }}
        </button>
      </div>
    </div>
  `,
styles: [
  `
    .confirm {
      padding: 20px 24px;
      width: 100%;
      max-width: 420px;
      box-sizing: border-box;
    }
    .confirm-title {
      margin: 0 0 10px;
      font-size: 1.125rem;
      font-weight: 700;
      color: var(--color-ink);
    }
    .confirm-message {
      margin: 0 0 24px;
      font-size: 0.9rem;
      line-height: 1.5;
      color: var(--color-muted);
    }
    .confirm-actions {
      display: flex;
      justify-content: flex-end;
      align-items: center;
      gap: 12px;
    }
  `,
],

})
export class ConfirmDialog {
  readonly data = inject<ConfirmDialogData>(MAT_DIALOG_DATA);
  private readonly ref = inject(MatDialogRef<ConfirmDialog>);

  close(result: boolean): void {
    this.ref.close(result);
  }
}
