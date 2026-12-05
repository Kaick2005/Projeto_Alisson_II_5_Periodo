# Core do frontend

Contém infraestrutura transversal do aplicativo, sem regras de uma feature específica.

- `http/api-url.ts` define o token `API_URL`, com valor padrão `/api`.
- `auth/` contém `AuthService`, guard genérico, interceptor e testes de sessão.
- O interceptor envia Bearer apenas para chamadas privadas à API e encerra uma sessão inválida em `401`.
- Guards genéricos controlam a navegação autenticada e por perfil; a autorização efetiva pertence à API.

Clientes HTTP e contratos de receitas, preparos, favoritos e relatórios pertencem a `features/*/data-access` e `features/*/models`.
