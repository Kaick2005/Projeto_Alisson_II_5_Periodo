import { Component, DestroyRef, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { CookingApi } from '../data-access/cooking-api';
import { RecipeApi } from '../../recipes/data-access/recipe-api';
import { Preparation, Recipe } from '../../recipes/models/recipe.models';

@Component({
  imports: [ReactiveFormsModule, DatePipe],
  template: `
    <section class="page-shell">
      <header class="page-heading">
        <p class="eyebrow">MINHA COZINHA</p>
        <h1>Meus preparos</h1>
      </header>
      <section class="panel">
        <h2>Agendar um preparo</h2>
        <form class="filter-form" [formGroup]="form" (ngSubmit)="schedule()">
          <label>Receita
            <select formControlName="receitaId">
              <option [ngValue]="0">Escolha uma receita</option>
              @for (recipe of recipes(); track recipe.id) {
                <option [ngValue]="recipe.id">{{ recipe.nome }} · {{ recipe.tempoPreparoMinutos }} min</option>
              }
            </select>
          </label>
          <label>Data e hora <input formControlName="inicio" type="datetime-local" required /></label>
          <label>Porções <input formControlName="porcoes" type="number" min="1" max="100" required /></label>
          <button class="primary-button" [disabled]="saving()">Agendar</button>
        </form>
        @if (form.controls.porcoes.touched && form.controls.porcoes.invalid) {
          <p class="field-error">Informe de 1 a 100 porções.</p>
        }
      </section>
      @if (error()) { <p class="message error-message" role="alert">{{ error() }}</p> }
      @if (message()) { <p class="message success-message" role="status">{{ message() }}</p> }
      <div class="filter-row">
        <label>Filtrar por status
          <select #status (change)="load(status.value)">
            <option value="">Todos</option><option>AGENDADO</option><option>EM_PREPARO</option>
            <option>CONCLUIDO</option><option>CANCELADO</option>
          </select>
        </label>
      </div>
      <div class="recipe-grid">
        @for (preparation of preparations(); track preparation.id) {
          <article class="recipe-card">
            <p class="eyebrow">{{ preparation.status }}</p>
            <h2>{{ preparation.receitaNome }}</h2>
            <p>{{ preparation.inicio | date:'short' }} · {{ preparation.porcoes }} porções</p>
            <div class="action-row">
              @if (preparation.status === 'AGENDADO') {
                <button class="secondary-button" (click)="start(preparation)">Iniciar preparo</button>
                <button class="secondary-button" (click)="cancel(preparation)">Cancelar</button>
              } @else if (preparation.status === 'EM_PREPARO') {
                <button class="primary-button" (click)="complete(preparation)">Concluir preparo</button>
              }
            </div>
          </article>
        } @empty {
          <p>Nenhum preparo encontrado.</p>
        }
      </div>
    </section>
  `,
})
export class Preparations {
  private readonly cooking = inject(CookingApi);
  private readonly recipeApi = inject(RecipeApi);
  private readonly destroyRef = inject(DestroyRef);
  private readonly route = inject(ActivatedRoute);
  protected readonly recipes = signal<Recipe[]>([]);
  protected readonly preparations = signal<Preparation[]>([]);
  protected readonly error = signal('');
  protected readonly message = signal('');
  protected readonly saving = signal(false);
  protected readonly form = inject(FormBuilder).nonNullable.group({
    receitaId: [0, [Validators.min(1)]],
    inicio: ['', Validators.required],
    porcoes: [2, [Validators.required, Validators.min(1), Validators.max(100)]],
  });

  constructor() {
    const initialRecipe = Number(this.route.snapshot.queryParamMap.get('receitaId'));
    if (initialRecipe > 0) this.form.controls.receitaId.setValue(initialRecipe);
    this.recipeApi.list().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (page) => this.recipes.set(page.content),
      error: (error: unknown) => this.error.set(apiMessage(error, 'Não foi possível carregar as receitas.')),
    });
    this.load();
  }

  protected schedule(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid || this.saving()) return;
    const value = this.form.getRawValue();
    const start = new Date(value.inicio);
    if (!Number.isFinite(start.getTime())) {
      this.error.set('Informe uma data e hora válidas.');
      return;
    }
    this.saving.set(true);
    this.error.set('');
    this.cooking.schedule(value.receitaId, start.toISOString(), value.porcoes)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.saving.set(false);
          this.message.set('Preparo agendado com sucesso.');
          this.form.controls.inicio.reset('');
          this.load();
        },
        error: (error: unknown) => {
          this.saving.set(false);
          this.error.set(apiMessage(error, 'Não foi possível agendar o preparo.'));
        },
      });
  }

  protected load(status?: string): void {
    this.cooking.list(status).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (items) => this.preparations.set(items),
      error: (error: unknown) => this.error.set(apiMessage(error, 'Não foi possível carregar seus preparos.')),
    });
  }

  protected start(preparation: Preparation): void {
    this.act(this.cooking.start(preparation.id), 'Preparo iniciado.');
  }

  protected complete(preparation: Preparation): void {
    this.act(this.cooking.complete(preparation.id), 'Preparo concluído.');
  }

  protected cancel(preparation: Preparation): void {
    this.cooking.cancel(preparation.id).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.message.set('Preparo cancelado.');
        this.load();
      },
      error: (error: unknown) => this.error.set(apiMessage(error, 'Não foi possível cancelar o preparo.')),
    });
  }

  private act(request: import('rxjs').Observable<Preparation>, message: string): void {
    request.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.message.set(message);
        this.load();
      },
      error: (error: unknown) => this.error.set(apiMessage(error, 'Não foi possível atualizar o preparo.')),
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
