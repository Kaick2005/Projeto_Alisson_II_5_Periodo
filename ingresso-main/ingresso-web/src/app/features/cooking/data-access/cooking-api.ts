import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { API_URL } from '../../../core/http/api-url';
import { Preparation, UsageReport } from '../../recipes/models/recipe.models';

@Injectable({ providedIn: 'root' })
export class CookingApi {
  private readonly http = inject(HttpClient);
  private readonly api = inject(API_URL);

  list(status?: string) {
    const params = status ? new HttpParams().set('status', status) : undefined;
    return this.http.get<Preparation[]>(`${this.api}/preparos`, { params });
  }

  schedule(receitaId: number, inicio: string, porcoes: number) {
    return this.http.post<Preparation>(`${this.api}/preparos`, { receitaId, inicio, porcoes });
  }

  start(id: number) {
    return this.http.patch<Preparation>(`${this.api}/preparos/${id}/iniciar`, {});
  }

  complete(id: number) {
    return this.http.patch<Preparation>(`${this.api}/preparos/${id}/concluir`, {});
  }

  cancel(id: number) {
    return this.http.patch<void>(`${this.api}/preparos/${id}/cancelar`, {});
  }

  report() {
    return this.http.get<UsageReport>(`${this.api}/relatorios/uso`);
  }
}
