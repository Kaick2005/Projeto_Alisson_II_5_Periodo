# Caderno de Receitas

Aplicação web e API REST para publicar, consultar e organizar preparos de receitas culinárias. A solução mantém projetos independentes em Java/Spring Boot e Angular.

## Integrantes

- [Preencher nome do(a) integrante 1]
- [Preencher nome do(a) integrante 2]
- [Preencher outros integrantes, se aplicável]

## Tema e funcionalidades por perfil

| Perfil | Funcionalidades |
| --- | --- |
| Visitante | Consultar receitas publicadas, pesquisar por nome/categoria/tempo, criar conta e entrar. |
| COZINHEIRO | Favoritar receitas, agendar preparos, consultar o histórico, iniciar/concluir/cancelar preparos e avaliar receitas após concluí-las. |
| CHEF | Criar e editar receitas próprias, publicar/inativar receitas, consultar preparos e relatório de uso das próprias receitas. |
| ADMIN | Moderar receitas, gerenciar convites de CHEF, consultar todas as receitas e o relatório de uso. |

O servidor é a autoridade para autenticação, perfil, ownership e transições; guards e claims do navegador servem somente à experiência de interface.

## Regras de negócio

1. Nome da receita obrigatório, com 3 a 120 caracteres; o tempo de preparo é inteiro de 1 a 1.440 minutos.
2. O mesmo autor não pode cadastrar receitas com nomes equivalentes sem diferenciar maiúsculas ou acentos.
3. Cada receita exige de 1 a 50 ingredientes; não admite ingredientes repetidos e cada quantidade deve ser maior que zero.
4. Publicação exige modo de preparo e ao menos um ingrediente.
5. Receita com preparos ativos não pode ser excluída; pode ser inativada. Receitas inativas não aparecem no catálogo nem aceitam novos preparos.
6. CHEF administra somente as próprias receitas; ADMIN pode administrar qualquer receita.
7. Só receitas publicadas podem ser agendadas. Data/hora deve ser futura e porções devem estar entre 1 e 100.
8. Preparos do mesmo usuário não podem se sobrepor: o fim é calculado com o tempo de preparo da receita. Conflitos retornam HTTP 409.
9. Cada usuário pode ter no máximo cinco preparos AGENDADOS por dia; a mesma receita não pode ser agendada duas vezes no mesmo horário.
10. Cancelamento só é permitido até 60 minutos antes do início e enquanto o preparo estiver AGENDADO.
11. Transições válidas: AGENDADO → EM_PREPARO → CONCLUIDO ou AGENDADO → CANCELADO.
12. COZINHEIRO consulta e altera somente os próprios preparos.
13. Favoritos são por usuário e receita. Uma avaliação de 1 a 5 por usuário/receita só é aceita após preparo concluído.

## Adaptações do domínio

| Marketplace Ingresso | Caderno de Receitas |
| --- | --- |
| Evento | Receita |
| Oferta/categoria de ingresso | Ingrediente da receita; categorias culinárias classificam receitas |
| PRODUTOR | CHEF |
| USER/comprador | COZINHEIRO |
| Pedido | Preparo agendado |
| Estado do pedido | AGENDADO, EM_PREPARO, CONCLUIDO, CANCELADO |
| Check-in | Iniciar e concluir preparo |
| QR Code do ingresso | QR Code que compartilha a página pública da receita |
| Relatório financeiro | Relatório de uso, sem valores financeiros |

Pagamento e reembolso não se aplicam: não há cobrança nem movimentação de dinheiro. Entrada offline, staff de eventos, setores/assentos e entrega de ingresso por e-mail foram removidos do fluxo de produto por não terem equivalente culinário. O QR foi adaptado para compartilhamento público da receita, não para controle de acesso.

## Entidades

```text
Usuario 1 ── * Receita * ── 1 CategoriaReceita
                   │
                   ├── * IngredienteReceita
                   ├── * PreparoAgendado * ── 1 Usuario
                   ├── * Favorito * ── 1 Usuario
                   └── * Avaliacao * ── 1 Usuario
```

## Endpoints principais

- Públicos: `POST /api/usuarios`, `POST /api/auth/login`, `GET /api/receitas`, `GET /api/receitas/{id}`.
- CHEF/ADMIN: `POST /api/receitas`, `PUT /api/receitas/{id}`, `PATCH /api/receitas/{id}/publicar`, `PATCH /api/receitas/{id}/inativar`, `GET /api/chef/receitas`.
- COZINHEIRO: `POST/GET /api/preparos`, `GET /api/preparos/{id}`, `PATCH /api/preparos/{id}/cancelar|iniciar|concluir`, `/api/favoritos` e avaliações.
- ADMIN: convites de CHEF em `/api/admin/convites/chefs`, moderação via `/api/receitas` e relatório `GET /api/relatorios/uso`.

O catálogo aceita `nome`, `categoria`, `tempoMax` e paginação Spring Data. Veja os READMEs dos módulos para detalhes de payloads e execução.

## Usuários de demonstração

A migration Flyway cria as contas abaixo com a senha local de demonstração `password`:

| Perfil | E-mail |
| --- | --- |
| ADMIN | `admin@receitas.local` |
| CHEF | `chef.ana@receitas.local`, `chef.bruno@receitas.local` |
| COZINHEIRO | `cozinheiro.caio@receitas.local`, `cozinheira.dora@receitas.local` |

Use essas credenciais somente em banco local de demonstração. A migration também cria oito receitas publicadas. O cadastro público não aceita concessão de perfil privilegiado.

## Executar

Pré-requisitos: JDK 25, Node.js 22 e npm. Os módulos não têm agregador e devem ser iniciados separadamente.

```sh
cd ingresso-api
export TOKEN_SECRET="$(openssl rand -hex 32)"
./mvnw spring-boot:run
```

`TOKEN_SECRET` precisa conter pelo menos 64 bytes UTF-8. A API fica em `http://localhost:8081`; Flyway aplica migrations ao iniciar.

```sh
cd ingresso-web
npm ci
npm start
```

Abra `http://localhost:4200`. O proxy local encaminha `/api/**` à API; não é configuração de produção. H2 em arquivo e console H2 opt-in são somente para desenvolvimento local confiável.

## Testes

```sh
cd ingresso-api
export TOKEN_SECRET="$(openssl rand -hex 32)"
./mvnw test

cd ../ingresso-web
npm ci
npm test -- --watch=false
npm run build
```

## Documentação

- [Arquitetura](docs/Arquitetura%20do%20Sistema.md) · [Objetivo](docs/Objetivo%20do%20Sistema.md) · [Funcionalidades](docs/Funcionalidades%20a%20Implementar.md)
- [API](ingresso-api/README.md) · [Frontend](ingresso-web/README.md) · [Especificações](docs/specs/)

> Migração de dados: V12 adiciona o domínio de receitas ao schema Flyway existente. As tabelas legadas de eventos e pedidos não são apagadas automaticamente; use um banco local vazio apenas se quiser reiniciar completamente os dados e o histórico de migrations.
