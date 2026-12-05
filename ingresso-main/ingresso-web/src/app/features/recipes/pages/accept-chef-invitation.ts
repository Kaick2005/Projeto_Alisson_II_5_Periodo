import { Component, DestroyRef, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ChefApi } from '../data-access/chef-api';

@Component({
  imports: [ReactiveFormsModule],
  template: `
    <section class="page-shell narrow-shell">
      <p class="eyebrow">CONVITE</p>
      <h1>Aceitar convite de CHEF</h1>
      <form class="stack-form" [formGroup]="form" (ngSubmit)="accept()">
        <label>Token do convite <input formControlName="token" autocomplete="off" required /></label>
        <button class="primary-button" [disabled]="pending()">Aceitar convite</button>
      </form>
      @if (error()) { <p class="message error-message" role="alert">{{ error() }}</p> }
    </section>
  `,
})
export class AcceptChefInvitation {
  private readonly api = inject(ChefApi);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);
  protected readonly pending = signal(false);
  protected readonly error = signal('');
  protected readonly form = inject(FormBuilder).nonNullable.group({
    token: ['', Validators.required],
  });

  protected accept(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid || this.pending()) return;
    this.pending.set(true);
    this.api.accept(this.form.controls.token.value.trim()).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => void this.router.navigate(['/chef/receitas']),
      error: (error: unknown) => {
        this.pending.set(false);
        this.error.set(apiMessage(error, 'Não foi possível aceitar o convite.'));
      },
    });
  }
}

function apiMessage(error: unknown, fallback: string): string {
  if (typeof error === 'object' && error && 'error' in error) {
    const body = error.error;
    if (typeof body === 'object' && body && 'message' in body && typeof body.message === 'string')
      return body.message;
  }
  return fallback;
}
