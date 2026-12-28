import { Component, Input, OnChanges, OnDestroy, OnInit, inject, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { Subscription, interval } from 'rxjs';
import { DashboardApiService } from '../../service/dashboard-api.service';
import { UsageEvent } from '../../model/dashboard.model';

type Series = { id: string; name: string; color: string; values: number[] };
const COLORS = ['#2563eb','#16a34a','#9333ea','#ea580c','#0891b2','#db2777','#64748b'];
@Component({ selector: 'app-usage-history', standalone: true, imports: [DecimalPipe], templateUrl: './usage-history.html', styleUrl: './usage-history.scss' })
export class UsageHistoryComponent implements OnInit, OnChanges, OnDestroy {
  @Input() admin = false;
  private api = inject(DashboardApiService);
  private timer?: Subscription;
  private request?: Subscription;
  private ready = false;
  readonly days = signal(7);
  readonly events = signal<UsageEvent[]>([]);
  readonly error = signal(false);
  readonly loading = signal(false);
  readonly hidden = signal<string[]>([]);
  readonly labels = signal<string[]>([]);
  readonly cpu = signal<Series[]>([]);
  readonly gpu = signal<Series[]>([]);
  readonly cpuMax = signal(1);
  readonly gpuMax = signal(1);
  readonly ranges = [7, 30, 90];
  ngOnInit() { this.ready = true; this.load(); this.timer = interval(15000).subscribe(() => this.load()); }
  ngOnChanges() { if (this.ready) { this.events.set([]); this.cpu.set([]); this.gpu.set([]); this.hidden.set([]); this.load(); } }
  ngOnDestroy() { this.timer?.unsubscribe(); this.request?.unsubscribe(); }
  range(n: number) { if (n === this.days()) return; this.days.set(n); this.events.set([]); this.cpu.set([]); this.gpu.set([]); this.hidden.set([]); this.load(); }
  load() {
    this.request?.unsubscribe(); this.loading.set(true); this.error.set(false);
    this.request = this.api.usageHistory(this.admin, this.days()).subscribe({
      next: rows => { this.events.set(rows); this.build(rows); this.loading.set(false); },
      error: () => { this.error.set(true); this.loading.set(false); }
    });
  }
  toggle(id: string) { this.hidden.update(a => a.includes(id) ? a.filter(x => x !== id) : [...a, id]); }
  visible(id: string) { return !this.hidden().includes(id); }
  private build(rows: UsageEvent[]) {
    const n = this.days(), now = new Date(), end = Date.UTC(now.getUTCFullYear(), now.getUTCMonth(), now.getUTCDate());
    const start = end - (n - 1) * 86400000;
    const dates = Array.from({length:n}, (_,i) => new Date(start+i*86400000).toISOString().slice(0,10));
    this.labels.set(dates);
    const users = new Map<string, {name:string; cpu:number[]; gpu:number[]}>();
    for (const r of rows) {
      const i = dates.indexOf(r.finishedAt.slice(0,10)); if (i < 0) continue;
      let u = users.get(r.userId);
      if (!u) { u = {name:r.userName || r.userId, cpu:Array(n).fill(0), gpu:Array(n).fill(0)}; users.set(r.userId,u); }
      (r.gpu ? u.gpu : u.cpu)[i] += r.seconds / 3600;
    }
    const cpu: Series[] = [], gpu: Series[] = [];
    [...users.entries()].sort(([a],[b]) => a.localeCompare(b)).forEach(([id,u],i) => {
      const common = {id, name:u.name, color:COLORS[i % COLORS.length]};
      cpu.push({...common,values:u.cpu}); gpu.push({...common,values:u.gpu});
    });
    this.cpu.set(cpu); this.gpu.set(gpu);
    this.cpuMax.set(Math.max(0.001,...cpu.flatMap(s=>s.values))); this.gpuMax.set(Math.max(0.001,...gpu.flatMap(s=>s.values)));
  }
  x(i: number) { return 48 + i * 490 / Math.max(1,this.days()-1); }
  y(v: number, max: number) { return 154 - v / max * 130; }
  points(s: Series, max: number) { return s.values.map((v,i) => `${this.x(i)},${this.y(v,max)}`).join(' '); }
  ticks() { const n=this.days(); return Array.from({length:Math.min(5,n)},(_,i)=>Math.round(i*(n-1)/(Math.min(5,n)-1))); }
  shortDate(i: number) { return this.labels()[i]?.slice(5).split('-').reverse().join('/') || ''; }
}
