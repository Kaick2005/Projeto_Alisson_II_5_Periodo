import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth/auth.service';

@Component({
  imports: [RouterOutlet, RouterLink],
  selector: 'app-root',
  templateUrl: './app.html',
})
export class App {
  protected readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  protected hasRole(role: string): boolean {
    return this.auth.session()?.perfis.includes(role) ?? false;
  }
  protected logout(): void {
    this.auth.clearSession();
    void this.router.navigate(['/entrar']);
  }
}
