# API do Caderno de Receitas

API REST Java 25/Spring Boot com JWT, JPA, Flyway e H2. As camadas seguem `controller` → interfaces em `service` → implementações em `service.impl` → `repository`; contratos de aplicação ficam em `service.dto`.

## Executar e testar

```sh
cd ingresso-api
export TOKEN_SECRET="$(openssl rand -hex 32)"
./mvnw spring-boot:run
./mvnw test
```

Configure `TOKEN_SECRET` com pelo menos 64 bytes UTF-8; não existe segredo padrão no código. A API inicia na porta `8081`. O H2 em arquivo usa `./data/ingresso`; Flyway aplica migrations e Hibernate valida o schema. O console H2 está desativado por padrão e deve permanecer restrito a ambiente local confiável.

Configurações usuais: `TOKEN_SECRET`, `INGRESSO_DB_URL`, `INGRESSO_DB_USERNAME`, `INGRESSO_DB_PASSWORD`, `H2_CONSOLE_ENABLED`, `JPA_SHOW_SQL` e `PORT`.

## Contratos principais

| Verbo e caminho | Acesso | Descrição |
| --- | --- | --- |
| `POST /api/usuarios` | Público | Cadastro; o servidor define o perfil COZINHEIRO. |
| `POST /api/auth/login` | Público | Autentica e retorna JWT. |
| `GET /api/receitas` | Público | Lista receitas publicadas com `nome`, `categoria`, `tempoMax` e paginação. |
| `GET /api/receitas/{id}` | Público | Detalhe de receita publicada. |
| `POST /api/receitas` | CHEF/ADMIN | Cria receita como rascunho. |
| `PUT /api/receitas/{id}` | CHEF/ADMIN | Edita receita respeitando ownership. |
| `PATCH /api/receitas/{id}/publicar` | CHEF/ADMIN | Publica após validação de modo e ingredientes. |
| `PATCH /api/receitas/{id}/inativar` | CHEF/ADMIN | Inativa a receita. |
| `GET /api/chef/receitas` | CHEF/ADMIN | Lista receitas gerenciáveis. |
| `POST /api/preparos`, `GET /api/preparos` | COZINHEIRO | Agenda e lista preparos próprios. |
| `GET /api/preparos/{id}` | COZINHEIRO | Consulta preparo próprio. |
| `PATCH /api/preparos/{id}/cancelar\|iniciar\|concluir` | COZINHEIRO | Executa transição permitida. |
| `GET/POST/DELETE /api/favoritos` | COZINHEIRO | Lista, adiciona ou remove favoritos. |
| `POST /api/receitas/{id}/avaliacoes` | COZINHEIRO | Avalia após preparo concluído. |
| `POST /api/admin/convites/chefs` | ADMIN | Cria convite de uso único para CHEF. |
| `POST /api/convites/chefs/aceitar` | Autenticado | Aceita convite vinculado à identidade. |
| `GET /api/relatorios/uso` | CHEF/ADMIN | Relatório de uso; CHEF tem escopo próprio. |

Erros de validação são expostos como HTTP 400; autenticação/autorização como 401/403; recursos ausentes como 404 e conflitos de regra como 409.

## Regras e segurança

Controllers adaptam HTTP e DTOs; autorização e ownership também são verificados no servidor. A regra de papel não depende de dados enviados pelo cliente. Serviços públicos são interfaces, implementações ficam em `service.impl` e contratos não expõem entidades JPA, repositories, tipos HTTP ou principals.

Receitas impõem nome de 3–120 caracteres, tempo entre 1 e 1.440 minutos, unicidade normalizada por autor e 1–50 ingredientes válidos. Agendamentos exigem receita publicada, data futura, 1–100 porções, ausência de sobreposição e até cinco itens AGENDADOS por dia. Cancelamento só ocorre até 60 minutos antes do início; estados e ownership são validados no serviço.

## Banco e compatibilidade

`src/main/resources/db/migration` é a fonte de verdade. A migration V12 acrescenta categorias, receitas, ingredientes, preparos, favoritos e avaliações, constraints e dados de demonstração. Ela migra papéis para CHEF/COZINHEIRO, sem alterar migrations anteriores. O schema e parte do código de eventos/pedidos ainda coexistem por compatibilidade, mas as rotas antigas estão bloqueadas na configuração HTTP e não fazem parte do produto de receitas.

Seed local: `admin@receitas.local`, `chef.ana@receitas.local`, `chef.bruno@receitas.local`, `cozinheiro.caio@receitas.local`, `cozinheira.dora@receitas.local`; senha `password`, somente para demonstração local.

## Estrutura

- `controller`: contratos HTTP e mapeadores.
- `service`, `service.impl`, `service.dto`: casos de uso, regras e contratos de aplicação.
- `repository`, `model`: persistência e entidades.
- `config`, `security`: Spring Security stateless, JWT, CORS e erros.
- `src/main/resources/db/migration`: migrations Flyway.

Os testes incluem regras de fronteira arquitetural, autenticação, convites e cenários de receita/preparo. Consulte [arquitetura](../docs/Arquitetura%20do%20Sistema.md) e [README raiz](../README.md).
