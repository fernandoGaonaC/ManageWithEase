export function estadoBadgeClass(estado: string): string {
  const key = (estado ?? '').toLowerCase();
  if (key.includes('complet') || key.includes('cerrad')) {
    return 'badge bg-success/10 text-success';
  }
  if (key.includes('riesgo') || key.includes('cancel')) {
    return 'badge bg-danger/10 text-danger';
  }
  if (key.includes('progreso') || key.includes('activ')) {
    return 'badge bg-accent-soft text-accent';
  }
  return 'badge bg-canvas-alt text-muted';
}
