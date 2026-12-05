import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { API_URL } from '../../../core/http/api-url';

export interface ChefInvitation {
  id: number;
  email: string;
  token: string;
  expiresAt: string;
}

@Injectable({ providedIn: 'root' })
export class ChefApi {
  private readonly http = inject(HttpClient);
  private readonly api = inject(API_URL);

  invite(email: string) {
    return this.http.post<ChefInvitation>(`${this.api}/admin/convites/chefs`, { email });
  }

  revokeInvitation(id: number) {
    return this.http.delete<void>(`${this.api}/admin/convites/chefs/${id}`);
  }

  revokeChef(id: number) {
    return this.http.delete<void>(`${this.api}/admin/chefs/${id}`);
  }

  accept(token: string) {
    return this.http.post<void>(`${this.api}/convites/chefs/aceitar`, { token });
  }
}
