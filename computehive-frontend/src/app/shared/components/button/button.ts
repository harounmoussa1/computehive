import { Component, input } from '@angular/core';

@Component({
  selector: 'app-button',
  standalone: true,
  template: `
    <button
      [type]="type()"
      [disabled]="disabled()"
      [class]="
        'inline-flex items-center justify-center gap-2 ' +
        'rounded-lg px-4 py-2 text-sm font-medium ' +
        'transition-colors disabled:cursor-not-allowed ' +
        'disabled:opacity-50 ' + variantClasses()
      "
    >
      <ng-content />
    </button>
  `
})
export class ButtonComponent {
  variant = input<'primary' | 'secondary' | 'danger'>('primary');

  disabled = input(false);

  type = input<'button' | 'submit'>('button');

  variantClasses(): string {
    const variants = {
      primary: 'bg-primary-600 text-white hover:bg-primary-700',
      secondary: 'bg-white border border-slate-200 text-slate-700 hover:bg-slate-50',
      danger: 'bg-red-600 text-white hover:bg-red-700'
    };

    return variants[this.variant()];
  }
}