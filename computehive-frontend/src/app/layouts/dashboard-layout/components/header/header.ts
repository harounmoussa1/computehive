import { Component, inject } from '@angular/core';
import { AppIcon } from '../../../../shared/components/app-icon/app-icon';
import { AuthUiModuleService } from '../../../../features/auth/auth-ui-module.service';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [AppIcon],
  templateUrl: './header.html',
  styleUrl: './header.scss'
})
export class Header {
  readonly auth = inject(AuthUiModuleService);
  logout(): void {
    this.auth.logout().subscribe({ error: () => undefined });
  }
}
