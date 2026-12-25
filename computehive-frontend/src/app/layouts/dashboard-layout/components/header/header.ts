import { Component, inject } from '@angular/core';
import { AuthUiModuleService } from '../../../../features/auth/auth-ui-module.service';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [],
  templateUrl: './header.html',
  styleUrl: './header.scss'
})
export class Header {
  readonly auth = inject(AuthUiModuleService);
  logout(): void {
    this.auth.logout().subscribe({ error: () => undefined });
  }
}
