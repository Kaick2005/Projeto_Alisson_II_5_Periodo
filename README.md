[README.md](https://github.com/user-attachments/files/35914873/README.md)
# Projeto_Alisson_II_5_Periodo 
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
| CLIENTE | Favoritar receitas, agendar preparos, consultar o histórico, iniciar/concluir/cancelar preparos e avaliar receitas após concluí-las. |
| COZINHEIRO | Perfil de funcionário sem acesso a preparos, favoritos ou avaliações. |
| CHEF | Criar e editar receitas próprias, publicar/inativar receitas, consultar preparos e relatório de uso das próprias receitas. |
| ADMIN | Cadastrar e ativar funcionários, moderar receitas, gerenciar convites de CHEF, consultar todas as receitas e o relatório de uso. |

O servidor é a autoridade para autenticação, perfil, ownership e transições; guards e claims do navegador servem somente à experiência de interface.

### Domínios de e-mail

| Domínio exato | Perfil associado |
| --- | --- |
| `adm.com.br` | ADMIN |
| `chef.com.br` | CHEF |
| `cozinheiro.com.br` | COZINHEIRO |
| Qualquer outro domínio | CLIENTE no cadastro público |

O domínio identifica e valida a coerência da conta, mas nunca concede perfil sozinho. Cadastro público rejeita os três domínios reservados; ADMIN cria CHEF/COZINHEIRO pelo cadastro de funcionários com o domínio correspondente. O ADMIN define a senha inicial; a aplicação persiste somente o hash BCrypt e não oferece fluxo de troca automática. A autorização efetiva continua baseada nos perfis persistidos e verificados pelo servidor.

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
12. CLIENTE consulta e altera somente os próprios preparos.
13. Favoritos são por CLIENTE e receita. Uma avaliação de 1 a 5 por CLIENTE/receita só é aceita após preparo concluído.

## Escopo do produto

O produto concentra-se em receitas culinárias: catálogo, publicação, agendamento de preparos, favoritos, avaliações e relatórios de uso. O QR Code compartilha a página pública da receita. A autorização e o ownership são verificados pela API.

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
- CLIENTE: `POST/GET /api/preparos`, `GET /api/preparos/{id}`, `PATCH /api/preparos/{id}/cancelar|iniciar|concluir`, `/api/favoritos` e avaliações.
- ADMIN: cadastro/listagem/ativação de funcionários via `/api/admin/funcionarios`, convites de CHEF em `/api/admin/convites/chefs`, moderação via `/api/receitas` e relatório `GET /api/relatorios/uso`.

O catálogo aceita `nome`, `categoria`, `tempoMax` e paginação Spring Data. Veja os READMEs dos módulos para detalhes de payloads e execução.

## Usuários de demonstração

A migration Flyway V15 define a senha local de demonstração `Receitas@2026` para as contas abaixo:

| Perfil | E-mail |
| --- | --- |
| ADMIN | `admin@adm.com.br` |
| CHEF | `chef.ana@chef.com.br`, `chef.bruno@chef.com.br` |
| COZINHEIRO | `cozinheiro.fabio@cozinheiro.com.br` |
| CLIENTE | `cliente.caio@receitas.local`, `cliente.dora@receitas.local`, `cliente.eva@receitas.local` |

Senha local de demonstração: `Receitas@2026`. Use essas credenciais somente em banco local. A migration também cria oito receitas publicadas. O cadastro público não aceita concessão de perfil privilegiado.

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
- [Acessibilidade (WCAG 2.2 AA)](ingresso-web/README.md#acessibilidade-wcag-22-aa)
