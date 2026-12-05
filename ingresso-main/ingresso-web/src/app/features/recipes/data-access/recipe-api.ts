import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { API_URL } from '../../../core/http/api-url';
import { Recipe, RecipePage, RecipeRequest } from '../models/recipe.models';

@Injectable({ providedIn: 'root' })
export class RecipeApi {
  private readonly http = inject(HttpClient);
  private readonly api = inject(API_URL);

  list(filters: { nome?: string; categoria?: string; tempoMax?: number } = {}) {
    let params = new HttpParams();
    if (filters.nome) params = params.set('nome', filters.nome);
    if (filters.categoria) params = params.set('categoria', filters.categoria);
    if (filters.tempoMax) params = params.set('tempoMax', filters.tempoMax);
    return this.http.get<RecipePage>(`${this.api}/receitas`, { params });
  }

  get(id: number) {
    return this.http.get<Recipe>(`${this.api}/receitas/${id}`);
  }

  chefRecipes() {
    return this.http.get<RecipePage>(`${this.api}/chef/receitas`, { params: { size: 100 } });
  }

  create(request: RecipeRequest) {
    return this.http.post<Recipe>(`${this.api}/receitas`, request);
  }

  update(id: number, request: RecipeRequest) {
    return this.http.put<Recipe>(`${this.api}/receitas/${id}`, request);
  }

  publish(id: number) {
    return this.http.patch<Recipe>(`${this.api}/receitas/${id}/publicar`, {});
  }

  deactivate(id: number) {
    return this.http.patch<void>(`${this.api}/receitas/${id}/inativar`, {});
  }

  favorites() {
    return this.http.get<Recipe[]>(`${this.api}/favoritos`);
  }

  favorite(id: number) {
    return this.http.post<void>(`${this.api}/favoritos/${id}`, {});
  }

  unfavorite(id: number) {
    return this.http.delete<void>(`${this.api}/favoritos/${id}`);
  }

  rate(id: number, nota: number) {
    return this.http.post<void>(`${this.api}/receitas/${id}/avaliacoes`, { nota });
  }
}
