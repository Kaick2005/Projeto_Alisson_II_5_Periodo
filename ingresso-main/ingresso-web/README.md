# Frontend do Caderno de Receitas

Aplicação Angular standalone integrada à API REST em `../ingresso-api`. Textos e mensagens da interface estão em português; clientes HTTP e modelos permanecem organizados por funcionalidade.

## Executar

Requisitos: Node.js 22 e npm.

```sh
cd ingresso-api
export TOKEN_SECRET="$(openssl rand -hex 32)"
./mvnw spring-boot:run
```

Em outro terminal:

```sh
cd ingresso-web
npm ci
npm start
```

Acesse `http://localhost:4200`. `proxy.conf.json` encaminha `/api/**` para `http://localhost:8081` somente durante desenvolvimento.

## Jornadas e rotas

| Rota | Acesso e função |
| --- | --- |
| `/receitas`, `/receitas/:id` | Catálogo público, filtros e detalhe com QR de compartilhamento. |
| `/chef/receitas`, `/chef/receitas/nova`, `/chef/receitas/:id/editar` | Gestão de receitas CHEF/ADMIN. |
| `/admin/receitas`, `/admin/chefs` | Moderação e gestão de convites CHEF para ADMIN. |
| `/preparos`, `/favoritos` | Histórico e favoritos do COZINHEIRO. |
| `/relatorios/uso` | Relatório para CHEF/ADMIN, com escopo aplicado pelo backend. |
| `/entrar`, `/cadastro`, `/conta` | Autenticação, cadastro e sessão. |

O editor valida nome, tempo (1–1.440 minutos), ingredientes e campos de receita. Erros da API são mostrados na tela. A interface esconde ações indisponíveis, mas a autorização real continua no backend.

## Segurança e organização

`core/auth` contém sessão, interceptor Bearer e guards genéricos; `core/http` concentra a URL da API; cada feature mantém seus modelos e clientes em `data-access`; `shared` contém UI sem domínio. O token local apoia a interface e não é fonte de autorização. O interceptor envia Bearer somente para chamadas privadas à API.

Funcionalidades do marketplace sem equivalente culinário (checkout, pagamentos, reembolsos, scanner/entrada offline, staff de evento, assentos e entrega de ingressos) não integram a navegação atual. Arquivos e serviços legados ainda presentes no código não são rotas de produto.

## Verificação e produção

```sh
npm test -- --watch=false
npm run build
```

O build gera `dist/ingresso-web/browser`. Em produção, sirva o bundle Angular e configure reverse proxy para `/api/`; o proxy de desenvolvimento não é configuração de produção. Veja o [README raiz](../README.md) e a [arquitetura](../docs/Arquitetura%20do%20Sistema.md).
