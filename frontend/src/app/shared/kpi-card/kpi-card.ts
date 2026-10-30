import { Component, computed, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';

export type KpiTone = 'accent' | 'success' | 'warning' | 'danger' | 'neutral';

export interface KpiCardItem {
  id: string;
  label: string;
  value: string | number;
  subtitle?: string | null;
  icon: string;
  tone?: KpiTone;
  progress?: number | null;
  badge?: string | null;
  badgeTone?: KpiTone | null;
  footerLabel?: string | null;
  footerValue?: string | null;
  link?: string | null;
}

@Component({
  selector: 'app-kpi-card',
  imports: [MatCardModule, MatIconModule, RouterLink],
  templateUrl: './kpi-card.html',
  styleUrl: './kpi-card.css',
})
export class KpiCard {
  readonly label = input.required<string>();
  readonly value = input.required<string | number>();
  readonly subtitle = input<string | null>(null);
  readonly icon = input<string>('analytics');
  readonly tone = input<KpiTone>('accent');
  readonly progress = input<number | null>(null);
  readonly badge = input<string | null>(null);
  readonly badgeTone = input<KpiTone | null>(null);
  readonly footerLabel = input<string | null>(null);
  readonly footerValue = input<string | null>(null);
  readonly link = input<string | null>(null);

  readonly clampedProgress = computed(() => {
    const raw = this.progress();
    if (raw === null || raw === undefined || Number.isNaN(raw)) {
      return null;
    }
    return Math.max(0, Math.min(100, Math.round(raw)));
  });

  readonly iconClasses = computed(() => {
    switch (this.tone()) {
      case 'success':
        return 'kpi-icon bg-success/10 text-success';
      case 'warning':
        return 'kpi-icon bg-warning/10 text-warning';
      case 'danger':
        return 'kpi-icon bg-danger/10 text-danger';
      case 'neutral':
        return 'kpi-icon bg-canvas-alt text-muted';
      default:
        return 'kpi-icon bg-accent-soft text-accent';
    }
  });

  readonly progressClasses = computed(() => {
    switch (this.tone()) {
      case 'success':
        return 'progress-fill bg-success';
      case 'warning':
        return 'progress-fill bg-warning';
      case 'danger':
        return 'progress-fill bg-danger';
      case 'neutral':
        return 'progress-fill bg-muted';
      default:
        return 'progress-fill bg-accent';
    }
  });

  readonly badgeClasses = computed(() => {
    const activeTone = this.badgeTone() ?? this.tone();
    switch (activeTone) {
      case 'success':
        return 'badge bg-success/10 text-success';
      case 'warning':
        return 'badge bg-warning/10 text-warning';
      case 'danger':
        return 'badge bg-danger/10 text-danger';
      case 'neutral':
        return 'badge bg-canvas-alt text-muted';
      default:
        return 'badge bg-accent-soft text-accent';
    }
  });
}
