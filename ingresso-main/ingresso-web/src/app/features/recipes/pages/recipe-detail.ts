import { Component, DestroyRef, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import QRCode from 'qrcode';
import { AuthService } from '../../../core/auth/auth.service';
import { RecipeApi } from '../data-access/recipe-api';
import { Recipe } from '../models/recipe.models';

@Component({
  imports: [RouterLink],
  template: `
    <section class="page-shell">
      @if (error()) { <p class="message error-message" role="alert">{{ error() }}</p> }
      @if (recipe(); as item) {
        <p class="eyebrow">{{ item.categoria }} · {{ item.dificuldade }}</p>
        <h1>{{ item.nome }}</h1>
        <p class="lede">{{ item.descricao }}</p>
        <p>{{ item.tempoPreparoMinutos }} minutos · {{ item.porcoes }} porções</p>
        <div class="detail-grid">
          <section class="panel">
            <h2>Ingredientes</h2>
            <ul>
              @for (ingredient of item.ingredientes; track $index) {
                <li>{{ ingredient.quantidade }} {{ ingredient.unidade }} — {{ ingredient.nome }}</li>
              }
            </ul>
          </section>
          <section class="panel">
            <h2>Modo de preparo</h2>
            <p class="instructions">{{ item.modoPreparo }}</p>
          </section>
        </div>
        <div class="action-row">
          @if (isCook()) {
            <button class="primary-button" (click)="favorite()">{{ favoriteLabel() }}</button>
            <a class="secondary-button" [routerLink]="['/preparos']" [queryParams]="{ receitaId: item.id }">
              Agendar preparo
            </a>
            <label class="rating-control">Avaliar
              <select #rating><option value="5">5</option><option value="4">4</option>
                <option value="3">3</option><option value="2">2</option><option value="1">1</option>
              </select>
              <button class="secondary-button" (click)="rate(+rating.value)">Enviar nota</button>
            </label>
          }
        </div>
        @if (message()) { <p class="message success-message" role="status">{{ message() }}</p> }
        <aside class="share-card">
          <div><h2>Compartilhe esta receita</h2><p>O QR Code abre a página pública desta receita.</p></div>
          @if (qr()) { <img [src]="qr()" alt="QR Code para compartilhar a receita" width="144" height="144" /> }
        </aside>
      } @else if (!error()) {
        <p role="status">Carregando receita…</p>
      }
    </section>
  `,
})
export class RecipeDetail {
  private readonly api = inject(RecipeApi);
  private readonly destroyRef = inject(DestroyRef);
  private readonly route = inject(ActivatedRoute);
  protected readonly auth = inject(AuthService);
  protected readonly recipe = signal<Recipe | null>(null);
  protected readonly qr = signal('');
  protected readonly error = signal('');
  protected readonly message = signal('');
  private favoriteState = false;

  constructor() {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.api.get(id).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (recipe) => {
        this.recipe.set(recipe);
        QRCode.toDataURL(new URL(`/receitas/${recipe.id}`, window.location.origin).toString())
          .then((url) => this.qr.set(url))
          .catch(() => this.error.set('Não foi possível gerar o QR Code de compartilhamento.'));
      },
      error: (error: unknown) => this.error.set(apiMessage(error, 'Receita não encontrada.')),
    });
  }

  protected isCook(): boolean {
    return this.auth.session()?.perfis.includes('COZINHEIRO') ?? false;
  }

  protected favoriteLabel(): string {
    return this.favoriteState ? 'Favoritada' : 'Favoritar receita';
  }

  protected favorite(): void {
    const recipe = this.recipe();
    if (!recipe) return;
    const action = this.favoriteState ? this.api.unfavorite(recipe.id) : this.api.favorite(recipe.id);
    action.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.favoriteState = !this.favoriteState;
        this.message.set(this.favoriteState ? 'Receita adicionada aos favoritos.' : 'Receita removida dos favoritos.');
      },
      error: (error: unknown) => this.error.set(apiMessage(error, 'Não foi possível atualizar os favoritos.')),
    });
  }

  protected rate(nota: number): void {
    const recipe = this.recipe();
    if (!recipe) return;
    this.api.rate(recipe.id, nota).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => this.message.set('Sua avaliação foi registrada.'),
      error: (error: unknown) => this.error.set(apiMessage(error, 'Não foi possível registrar a avaliação.')),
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
