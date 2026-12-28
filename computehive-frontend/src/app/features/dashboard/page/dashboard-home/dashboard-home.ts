import { UsageHistoryComponent } from '../../components/usage-history/usage-history';
import { Component, OnInit, inject, DestroyRef } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { interval } from 'rxjs';
import { RouterLink } from '@angular/router';
import { DatePipe, DecimalPipe } from '@angular/common';
import { DashboardUiModuleService } from '../../dashboard-ui-module.service';
import { AppIcon } from '../../../../shared/components/app-icon/app-icon';
import { JobStatusComponent } from '../../../../shared/components/job-status/job-status';
@Component({ selector: 'app-dashboard-home', standalone: true, imports: [RouterLink, DatePipe, DecimalPipe, AppIcon, JobStatusComponent, UsageHistoryComponent], templateUrl: './dashboard-home.html', styleUrl: './dashboard-home.scss' })
export class DashboardHome implements OnInit {
 readonly dashboard = inject(DashboardUiModuleService); private readonly destroyRef = inject(DestroyRef);
 ngOnInit(): void { this.dashboard.load(); interval(15000).pipe(takeUntilDestroyed(this.destroyRef)).subscribe(() => this.dashboard.load()); }
}
