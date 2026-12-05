import { Component, DestroyRef, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RecipeApi } from '../data-access/recipe-api';
import { Recipe, RecipeIngredient, RecipeRequest } from '../models/recipe.models';

@Component({
  imports: [ReactiveFormsModule, RouterLink],
  template: `
    <section class="page-shell narrow-shell">
      <a routerLink="/chef/receitas">← Minhas receitas</a>
      <p class="eyebrow">CADERNO DO CHEF</p>
      <h1>{{ editing() ? 'Editar receita' : 'Criar receita' }}</h1>
      <form class="stack-form" [formGroup]="form" (ngSubmit)="save()">
        <label>Nome
          <input formControlName="nome" minlength="3" maxlength="120" required />
        </label>
        @if (form.controls.nome.touched && form.controls.nome.invalid) {
          <p class="field-error">Informe um nome com 3 a 120 caracteres.</p>
        }
        <label>Categoria <input formControlName="categoria" required /></label>
        <label>Descrição <textarea formControlName="descricao" rows="3"></textarea></label>
        <label>Tempo de preparo (minutos)
          <input formControlName="tempoPreparoMinutos" type="number" min="1" max="1440" required />
        </label>
        @if (form.controls.tempoPreparoMinutos.touched && form.controls.tempoPreparoMinutos.invalid) {
          <p class="field-error">O tempo deve ser um número inteiro entre 1 e 1.440 minutos.</p>
        }
        <label>Porções <input formControlName="porcoes" type="number" min="1" max="100" required /></label>
        <label>Dificuldade
          <select formControlName="dificuldade">
            <option>Fácil</option><option>Média</option><option>Difícil</option>
          </select>
        </label>
        <label>Modo de preparo <textarea formControlName="modoPreparo" rows="6"></textarea></label>
        <label>Ingredientes (um por linha: nome | quantidade | unidade)
          <textarea formControlName="ingredientes" rows="6" placeholder="Farinha | 200 | g"></textarea>
        </label>
        @if (error()) { <p class="message error-message" role="alert">{{ error() }}</p> }
        @if (message()) { <p class="message success-message" role="status">{{ message() }}</p> }
        <button class="primary-button" [disabled]="saving()">
          {{ saving() ? 'Salvando…' : 'Salvar como rascunho' }}
        </button>
      </form>
    </section>
  `,
})
export class RecipeEditor {
  private readonly api = inject(RecipeApi);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly destroyRef = inject(DestroyRef);
  protected readonly saving = signal(false);
  protected readonly error = signal('');
  protected readonly message = signal('');
  protected readonly editing = signal(false);
  private recipeId?: number;
  protected readonly form = inject(FormBuilder).nonNullable.group({
    nome: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(120)]],
    categoria: ['', Validators.required],
    descricao: [''],
    tempoPreparoMinutos: [30, [Validators.required, Validators.min(1), Validators.max(1440)]],
    porcoes: [2, [Validators.required, Validators.min(1), Validators.max(100)]],
    dificuldade: ['Fácil', Validators.required],
    modoPreparo: [''],
    ingredientes: ['', Validators.required],
  });

  constructor() {
    const id = this.route.snapshot.paramMap.get('id');
    if (!id) return;
    this.recipeId = Number(id);
    this.editing.set(true);
    this.api.chefRecipes().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (page) => {
        const recipe = page.content.find((item) => item.id === this.recipeId);
        if (recipe) this.fill(recipe);
        else this.error.set('Receita não encontrada para edição.');
      },
      error: (error: unknown) => this.error.set(apiMessage(error, 'Não foi possível carregar a receita.')),
    });
  }

  protected save(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid || this.saving()) return;
    let ingredients: RecipeIngredient[];
    try {
      ingredients = this.parseIngredients(this.form.controls.ingredientes.value);
    } catch (error) {
      this.error.set(error instanceof Error ? error.message : 'Confira a lista de ingredientes.');
      return;
    }
    const raw = this.form.getRawValue();
    const request: RecipeRequest = {
      nome: raw.nome.trim(),
      categoria: raw.categoria.trim(),
      descricao: raw.descricao.trim(),
      tempoPreparoMinutos: Number(raw.tempoPreparoMinutos),
      porcoes: Number(raw.porcoes),
      dificuldade: raw.dificuldade,
      modoPreparo: raw.modoPreparo.trim(),
      ingredientes: ingredients,
    };
    this.saving.set(true);
    this.error.set('');
    const operation = this.recipeId
      ? this.api.update(this.recipeId, request)
      : this.api.create(request);
    operation.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (recipe) => {
        this.saving.set(false);
        this.message.set('Receita salva como rascunho.');
        void this.router.navigate(['/chef/receitas']);
      },
      error: (error: unknown) => {
        this.saving.set(false);
        this.error.set(apiMessage(error, 'Não foi possível salvar a receita.'));
      },
    });
  }

  private fill(recipe: Recipe): void {
    this.form.patchValue({
      nome: recipe.nome,
      categoria: recipe.categoria,
      descricao: recipe.descricao ?? '',
      tempoPreparoMinutos: recipe.tempoPreparoMinutos,
      porcoes: recipe.porcoes,
      dificuldade: recipe.dificuldade,
      modoPreparo: recipe.modoPreparo ?? '',
      ingredientes: recipe.ingredientes
        .map((item) => `${item.nome} | ${item.quantidade} | ${item.unidade}`)
        .join('\n'),
    });
  }

  private parseIngredients(value: string): RecipeIngredient[] {
    const lines = value.split(/\r?\n/).map((line) => line.trim()).filter(Boolean);
    if (lines.length < 1 || lines.length > 50) throw new Error('Informe de 1 a 50 ingredientes.');
    return lines.map((line) => {
      const [nome, quantidade, unidade] = line.split('|').map((part) => part.trim());
      const parsedQuantity = Number(quantidade);
      if (!nome || !unidade || !Number.isFinite(parsedQuantity) || parsedQuantity <= 0)
        throw new Error('Use o formato nome | quantidade maior que zero | unidade em cada ingrediente.');
      return { nome, quantidade: parsedQuantity, unidade };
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
