import { Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DashboardUiModuleService } from '../../dashboard-ui-module.service';
import { AuthUiModuleService } from '../../../auth/auth-ui-module.service';
@Component({ selector: 'app-dashboard-home', standalone: true, imports: [RouterLink], templateUrl: './dashboard-home.html', styleUrl: './dashboard-home.scss' })
export class DashboardHome implements OnInit {
 readonly dashboard = inject(DashboardUiModuleService); readonly auth = inject(AuthUiModuleService);
 ngOnInit(): void { this.dashboard.load(); }
}
