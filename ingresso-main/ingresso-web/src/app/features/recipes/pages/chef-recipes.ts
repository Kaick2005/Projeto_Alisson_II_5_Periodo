import { Component, DestroyRef, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RecipeApi } from '../data-access/recipe-api';
import { Recipe } from '../models/recipe.models';

@Component({
  imports: [RouterLink],
  template: `
    <section class="page-shell">
      <header class="page-heading">
        <p class="eyebrow">ÁREA DO CHEF</p>
        <h1>Minhas receitas</h1>
        <a class="primary-button" routerLink="/chef/receitas/nova">Nova receita</a>
      </header>
      @if (error()) { <p class="message error-message" role="alert">{{ error() }}</p> }
      @if (message()) { <p class="message success-message" role="status">{{ message() }}</p> }
      <div class="recipe-grid">
        @for (recipe of recipes(); track recipe.id) {
          <article class="recipe-card">
            <p class="eyebrow">{{ recipe.status }} · {{ recipe.categoria }}</p>
            <h2>{{ recipe.nome }}</h2>
            <p>{{ recipe.tempoPreparoMinutos }} minutos</p>
            <div class="action-row">
              <a class="secondary-button" [routerLink]="['/chef/receitas', recipe.id, 'editar']">Editar</a>
              @if (recipe.status === 'RASCUNHO') {
                <button class="secondary-button" (click)="publish(recipe)">Publicar</button>
              }
              @if (recipe.status !== 'INATIVA') {
                <button class="secondary-button" (click)="deactivate(recipe)">Inativar</button>
              }
            </div>
          </article>
        } @empty {
          <p>Nenhuma receita cadastrada.</p>
        }
      </div>
    </section>
  `,
})
export class ChefRecipes {
  private readonly api = inject(RecipeApi);
  private readonly destroyRef = inject(DestroyRef);
  protected readonly recipes = signal<Recipe[]>([]);
  protected readonly error = signal('');
  protected readonly message = signal('');

  constructor() {
    this.load();
  }

  protected publish(recipe: Recipe): void {
    this.api.publish(recipe.id).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.message.set('Receita publicada.');
        this.load();
      },
      error: (error: unknown) => this.error.set(apiMessage(error, 'Não foi possível publicar a receita.')),
    });
  }

  protected deactivate(recipe: Recipe): void {
    this.api.deactivate(recipe.id).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.message.set('Receita inativada.');
        this.load();
      },
      error: (error: unknown) => this.error.set(apiMessage(error, 'Não foi possível inativar a receita.')),
    });
  }

  private load(): void {
    this.api.chefRecipes().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (page) => this.recipes.set(page.content),
      error: (error: unknown) => this.error.set(apiMessage(error, 'Não foi possível carregar suas receitas.')),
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
