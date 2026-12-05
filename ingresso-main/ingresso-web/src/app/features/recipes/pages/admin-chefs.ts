import { Component, DestroyRef, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ChefApi, ChefInvitation } from '../data-access/chef-api';

@Component({
  imports: [ReactiveFormsModule, DatePipe],
  template: `
    <section class="page-shell narrow-shell">
      <p class="eyebrow">ADMINISTRAÇÃO</p>
      <h1>Gerenciar CHEFs</h1>
      <form class="stack-form" [formGroup]="form" (ngSubmit)="invite()">
        <label>E-mail do convite <input formControlName="email" type="email" required /></label>
        <button class="primary-button" [disabled]="pending()">Criar convite</button>
      </form>
      @if (invitation(); as invite) {
        <section class="panel">
          <h2>Convite criado</h2>
          <p>Envie este token ao usuário convidado. Ele será exibido apenas agora.</p>
          <code>{{ invite.token }}</code>
          <p>Expira em {{ invite.expiresAt | date:'short' }}</p>
        </section>
      }
      <form class="stack-form" (submit)="$event.preventDefault(); revokeChef(userId.value)">
        <label>ID do usuário CHEF <input #userId type="number" min="1" required /></label>
        <button class="secondary-button" [disabled]="pending()">Revogar perfil CHEF</button>
      </form>
      @if (message()) { <p class="message success-message" role="status">{{ message() }}</p> }
      @if (error()) { <p class="message error-message" role="alert">{{ error() }}</p> }
    </section>
  `,
})
export class AdminChefs {
  private readonly api = inject(ChefApi);
  private readonly destroyRef = inject(DestroyRef);
  protected readonly pending = signal(false);
  protected readonly message = signal('');
  protected readonly error = signal('');
  protected readonly invitation = signal<ChefInvitation | null>(null);
  protected readonly form = inject(FormBuilder).nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
  });

  protected invite(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid || this.pending()) return;
    this.pending.set(true);
    this.error.set('');
    this.api.invite(this.form.controls.email.value.trim()).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (invitation) => {
        this.invitation.set(invitation);
        this.pending.set(false);
        this.message.set('Convite de CHEF criado.');
      },
      error: (error: unknown) => {
        this.pending.set(false);
        this.error.set(apiMessage(error, 'Não foi possível criar o convite.'));
      },
    });
  }

  protected revokeChef(value: string): void {
    const id = Number(value);
    if (!Number.isInteger(id) || id < 1) {
      this.error.set('Informe um ID de usuário válido.');
      return;
    }
    this.api.revokeChef(id).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => this.message.set('Perfil CHEF revogado.'),
      error: (error: unknown) => this.error.set(apiMessage(error, 'Não foi possível revogar o perfil.')),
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
