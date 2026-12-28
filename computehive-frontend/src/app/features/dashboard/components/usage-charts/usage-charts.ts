import { Component, Input } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { Usage } from '../../../quotas/model/quota.model';

@Component({
  selector: 'app-usage-charts',
  standalone: true,
  imports: [DecimalPipe],
  templateUrl: './usage-charts.html',
  styleUrl: './usage-charts.scss'
})
export class UsageChartsComponent {
  @Input() usages: Usage[] = [];
  readonly resources = ['cpuSeconds', 'gpuSeconds'] as const;
  hours(seconds: number): number { return seconds / 3600; }
  maximum(resource: 'cpuSeconds' | 'gpuSeconds'): number {
    return Math.max(0, ...this.usages.map(u => u[resource] || 0));
  }
  width(seconds: number, resource: 'cpuSeconds' | 'gpuSeconds'): number {
    const max = this.maximum(resource);
    return max ? 100 * seconds / max : 0;
  }
  name(usage: Usage): string { return usage.user.name || usage.user.id; }
}
