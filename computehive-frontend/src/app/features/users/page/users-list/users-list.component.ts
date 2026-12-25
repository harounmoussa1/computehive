import { Component, OnInit, inject } from '@angular/core';
import { DatePipe } from '@angular/common';
import { UsersUiModuleService } from '../../users-ui-module.service';
import { AccountAction } from '../../model/user.model';
@Component({ selector: 'app-users-list', standalone: true, imports: [DatePipe], templateUrl: './users-list.component.html', styleUrl: './users-list.component.scss' })
export class UsersListComponent implements OnInit {
 readonly vm = inject(UsersUiModuleService); ngOnInit() { this.vm.load(); }
 act(id: string, action: AccountAction) { const user = this.vm.items().find(x => x.id === id); if (user) this.vm.changeStatus(user, action); }
 toggle(id: string, allowed: boolean) { const user = this.vm.items().find(x => x.id === id); if (user) this.vm.setDiagnostics(user, allowed); }
}
