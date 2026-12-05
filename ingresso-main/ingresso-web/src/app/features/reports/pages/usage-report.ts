import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { CookingApi } from '../../cooking/data-access/cooking-api';
import { UsageReport } from '../../recipes/models/recipe.models';

@Component({
  template: `
    <section class="page-shell">
      <p class="eyebrow">ACOMPANHAMENTO</p>
      <h1>Relatório de uso</h1>
      @if (error()) { <p class="message error-message" role="alert">{{ error() }}</p> }
      @if (report(); as item) {
        <div class="stats-grid">
          <article class="panel"><h2>Agendados</h2><strong>{{ item.totalAgendados }}</strong></article>
          <article class="panel"><h2>Em preparo</h2><strong>{{ item.totalEmPreparo }}</strong></article>
          <article class="panel"><h2>Concluídos</h2><strong>{{ item.totalConcluidos }}</strong></article>
          <article class="panel"><h2>Cancelados</h2><strong>{{ item.totalCancelados }}</strong></article>
          <article class="panel"><h2>Tempo planejado</h2><strong>{{ item.tempoTotalPreparoMinutos }} min</strong></article>
        </div>
        <section class="panel">
          <h2>Receitas mais agendadas</h2>
          <ol>@for (recipe of item.receitasMaisAgendadas; track recipe.receitaId) {
            <li>{{ recipe.nome }} — {{ recipe.totalAgendamentos }} preparos</li>
          }</ol>
        </section>
      } @else if (!error()) {
        <p role="status">Carregando relatório…</p>
      }
    </section>
  `,
})
export class UsageReportPage {
  private readonly api = inject(CookingApi);
  private readonly destroyRef = inject(DestroyRef);
  protected readonly report = signal<UsageReport | null>(null);
  protected readonly error = signal('');

  constructor() {
    this.api.report().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (report) => this.report.set(report),
      error: (error: unknown) => this.error.set(apiMessage(error, 'Não foi possível carregar o relatório.')),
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
