import { Component, Input } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { Usage } from '../../quotas/model/quota.model';

@Component({selector:'app-usage-line', standalone:true, imports:[DecimalPipe], templateUrl:'./usage-line.html', styleUrl:'./usage-line.scss'})
export class UsageLine {
  @Input() resource: 'CPU' | 'GPU' = 'CPU';
  @Input() items: Usage[] = [];
  get points() {
    const values = this.items.map(u => ({name: u.user.name || u.user.id, value: this.resource === 'CPU' ? u.cpuSeconds : u.gpuSeconds}));
    const max = Math.max(1, ...values.map(p => p.value));
    return values.map((p, i) => ({...p, x: values.length === 1 ? 320 : 64 + i * 540 / (values.length - 1), y: 170 - p.value / max * 140}));
  }
  get max() { return Math.max(1, ...this.items.map(u => this.resource === 'CPU' ? u.cpuSeconds : u.gpuSeconds)); }
  get line() { return this.points.map(p => `${p.x},${p.y}`).join(' '); }
}
