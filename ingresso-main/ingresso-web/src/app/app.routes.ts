import { Routes } from '@angular/router';
import { authGuard, guestGuard, roleGuard } from './core/auth/auth.guard';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'receitas' },
  {
    path: 'receitas',
    title: 'Receitas | Caderno de Receitas',
    loadComponent: () => import('./features/recipes/pages/recipes').then((m) => m.Recipes),
  },
  {
    path: 'receitas/:id',
    title: 'Receita | Caderno de Receitas',
    loadComponent: () => import('./features/recipes/pages/recipe-detail').then((m) => m.RecipeDetail),
  },
  {
    path: 'chef/receitas',
    title: 'Minhas receitas | Caderno de Receitas',
    canActivate: [authGuard, roleGuard],
    data: { perfis: ['CHEF', 'ADMIN'] },
    loadComponent: () => import('./features/recipes/pages/chef-recipes').then((m) => m.ChefRecipes),
  },
  {
    path: 'chef/receitas/nova',
    title: 'Nova receita | Caderno de Receitas',
    canActivate: [authGuard, roleGuard],
    data: { perfis: ['CHEF', 'ADMIN'] },
    loadComponent: () => import('./features/recipes/pages/recipe-editor').then((m) => m.RecipeEditor),
  },
  {
    path: 'chef/receitas/:id/editar',
    title: 'Editar receita | Caderno de Receitas',
    canActivate: [authGuard, roleGuard],
    data: { perfis: ['CHEF', 'ADMIN'] },
    loadComponent: () => import('./features/recipes/pages/recipe-editor').then((m) => m.RecipeEditor),
  },
  {
    path: 'admin/receitas',
    title: 'Moderar receitas | Caderno de Receitas',
    canActivate: [authGuard, roleGuard],
    data: { perfis: ['ADMIN'] },
    loadComponent: () => import('./features/recipes/pages/chef-recipes').then((m) => m.ChefRecipes),
  },
  {
    path: 'admin/chefs',
    title: 'Gerenciar CHEFs | Caderno de Receitas',
    canActivate: [authGuard, roleGuard],
    data: { perfis: ['ADMIN'] },
    loadComponent: () => import('./features/recipes/pages/admin-chefs').then((m) => m.AdminChefs),
  },
  {
    path: 'convites/chefs/aceitar',
    title: 'Aceitar convite | Caderno de Receitas',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/recipes/pages/accept-chef-invitation').then((m) => m.AcceptChefInvitation),
  },
  {
    path: 'preparos',
    title: 'Meus preparos | Caderno de Receitas',
    canActivate: [authGuard, roleGuard],
    data: { perfis: ['COZINHEIRO'] },
    loadComponent: () => import('./features/cooking/pages/preparations').then((m) => m.Preparations),
  },
  {
    path: 'favoritos',
    title: 'Favoritos | Caderno de Receitas',
    canActivate: [authGuard, roleGuard],
    data: { perfis: ['COZINHEIRO'] },
    loadComponent: () => import('./features/favorites/pages/favorites').then((m) => m.Favorites),
  },
  {
    path: 'relatorios/uso',
    title: 'Relatório de uso | Caderno de Receitas',
    canActivate: [authGuard, roleGuard],
    data: { perfis: ['CHEF', 'ADMIN'] },
    loadComponent: () => import('./features/reports/pages/usage-report').then((m) => m.UsageReportPage),
  },
  {
    path: 'entrar',
    title: 'Entrar | Caderno de Receitas',
    canActivate: [guestGuard],
    loadComponent: () => import('./features/auth/pages/login').then((m) => m.Login),
  },
  {
    path: 'cadastro',
    title: 'Criar conta | Caderno de Receitas',
    canActivate: [guestGuard],
    loadComponent: () => import('./features/auth/pages/register').then((m) => m.Register),
  },
  {
    path: 'conta',
    title: 'Minha conta | Caderno de Receitas',
    canActivate: [authGuard],
    loadComponent: () => import('./features/auth/pages/account').then((m) => m.Account),
  },
  { path: '**', redirectTo: 'receitas' },
];
