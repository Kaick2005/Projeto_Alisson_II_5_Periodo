# Features do frontend

As rotas são lazy-loaded em `../app.routes.ts`. Cada funcionalidade mantém páginas, modelos e clientes de dados próximos de seu domínio.

- `auth`: autenticação e conta; sessão, guards genéricos e interceptor permanecem em `core`.
- `recipes`: catálogo, detalhe público com QR, editor CHEF e moderação ADMIN.
- `cooking`: agendamento, histórico e transições de preparo.
- `favorites`: favoritos do COZINHEIRO.
- `reports`: relatório de uso para CHEF/ADMIN.

`pages` contém componentes roteáveis, `data-access` contém integrações HTTP e `models` contém contratos. Componentes sem regra de domínio ficam em `shared`. Pastas de funcionalidades antigas ainda presentes no repositório não são importadas pelas rotas atuais.
