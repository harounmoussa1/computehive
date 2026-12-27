import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { MachinesUiModuleService } from '../../machines-ui-module.service';
import { AuthUiModuleService } from '../../../auth/auth-ui-module.service';

@Component({
  selector: 'app-machines-list',
  standalone: true,
  imports: [DatePipe],
  templateUrl: './machines-list.component.html',
  styleUrl: './machines-list.component.scss',
})
export class MachinesListComponent implements OnInit {
  readonly vm = inject(MachinesUiModuleService);
  readonly auth = inject(AuthUiModuleService);
  readonly copiedId = signal<string | null>(null);

  ngOnInit() {
    this.vm.load();
  }

  formatMemory(mb: number): string {
    if (mb >= 1024) {
      return `${(mb / 1024).toFixed(1)} GB`;
    }
    return `${mb} MB`;
  }

  async copyId(id: string) {
    try {
      await navigator.clipboard?.writeText(id);
      this.copiedId.set(id);
      setTimeout(() => {
        if (this.copiedId() === id) {
          this.copiedId.set(null);
        }
      }, 1500);
    } catch {
      // Ignore clipboard permission errors
    }
  }
}
