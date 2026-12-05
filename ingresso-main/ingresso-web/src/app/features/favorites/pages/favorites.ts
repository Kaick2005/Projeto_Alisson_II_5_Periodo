import { Component, DestroyRef, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RecipeApi } from '../../recipes/data-access/recipe-api';
import { Recipe } from '../../recipes/models/recipe.models';

@Component({
  imports: [RouterLink],
  template: `
    <section class="page-shell">
      <p class="eyebrow">SUA COLEÇÃO</p>
      <h1>Receitas favoritas</h1>
      @if (error()) { <p class="message error-message" role="alert">{{ error() }}</p> }
      <div class="recipe-grid">
        @for (recipe of recipes(); track recipe.id) {
          <article class="recipe-card">
            <p class="eyebrow">{{ recipe.categoria }} · {{ recipe.tempoPreparoMinutos }} min</p>
            <h2><a [routerLink]="['/receitas', recipe.id]">{{ recipe.nome }}</a></h2>
            <p>{{ recipe.descricao }}</p>
          </article>
        } @empty {
          <p>Você ainda não adicionou receitas aos favoritos.</p>
        }
      </div>
    </section>
  `,
})
export class Favorites {
  private readonly api = inject(RecipeApi);
  private readonly destroyRef = inject(DestroyRef);
  protected readonly recipes = signal<Recipe[]>([]);
  protected readonly error = signal('');

  constructor() {
    this.api.favorites().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (items) => this.recipes.set(items),
      error: (error: unknown) => this.error.set(apiMessage(error, 'Não foi possível carregar seus favoritos.')),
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
