import { Component, DestroyRef, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RecipeApi } from '../data-access/recipe-api';
import { Recipe } from '../models/recipe.models';
import { AuthService } from '../../../core/auth/auth.service';

@Component({
  imports: [RouterLink],
  template: `
    <section class="page-shell">
      <header class="page-heading">
        <p class="eyebrow">COZINHE COM PRAZER</p>
        <h1>Receitas para o seu dia</h1>
        <p>Encontre uma receita e planeje seu próximo preparo.</p>
      </header>
      <form class="filter-form" (submit)="$event.preventDefault(); search(nome.value, categoria.value, tempo.value)">
        <label>Nome <input #nome type="search" placeholder="Ex.: bolo de laranja" /></label>
        <label>Categoria <input #categoria placeholder="Doces, massas..." /></label>
        <label>Tempo máximo (min) <input #tempo type="number" min="1" max="1440" /></label>
        <button class="primary-button">Buscar</button>
      </form>
      @if (error()) { <p class="message error-message" role="alert">{{ error() }}</p> }
      @if (loading()) { <p role="status">Carregando receitas…</p> }
      <div class="recipe-grid">
        @for (recipe of recipes(); track recipe.id) {
          <article class="recipe-card">
            <p class="eyebrow">{{ recipe.categoria }} · {{ recipe.dificuldade }}</p>
            <h2><a [routerLink]="['/receitas', recipe.id]">{{ recipe.nome }}</a></h2>
            <p>{{ recipe.descricao }}</p>
            <footer>{{ recipe.tempoPreparoMinutos }} min · {{ recipe.porcoes }} porções</footer>
          </article>
        } @empty {
          @if (!loading()) { <p>Nenhuma receita encontrada. Ajuste os filtros e tente novamente.</p> }
        }
      </div>
    </section>
  `,
})
export class Recipes {
  private readonly api = inject(RecipeApi);
  private readonly destroyRef = inject(DestroyRef);
  protected readonly auth = inject(AuthService);
  protected readonly recipes = signal<Recipe[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal('');
  private nameFilter = '';
  private categoryFilter = '';
  private maxTime?: number;

  constructor() {
    this.load();
  }

  protected search(nome: string, categoria: string, tempo: string): void {
    this.nameFilter = nome.trim();
    this.categoryFilter = categoria.trim();
    const parsedTime = Number(tempo);
    this.maxTime = tempo.trim() && Number.isFinite(parsedTime) ? parsedTime : undefined;
    this.load();
  }

  private load(): void {
    this.loading.set(true);
    this.error.set('');
    this.api
      .list({ nome: this.nameFilter, categoria: this.categoryFilter, tempoMax: this.maxTime })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (page) => {
          this.recipes.set(page.content);
          this.loading.set(false);
        },
        error: (error: unknown) => {
          this.error.set(apiMessage(error, 'Não foi possível carregar as receitas.'));
          this.loading.set(false);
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
