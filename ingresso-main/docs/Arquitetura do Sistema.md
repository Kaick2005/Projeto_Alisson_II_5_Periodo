# Arquitetura do Sistema

**Escopo:** estado implementado no repositório, após a adaptação para Caderno de Receitas. A API e o frontend são projetos executáveis e implantáveis independentemente.

## Visão geral

| Módulo | Stack | Responsabilidade |
| --- | --- | --- |
| [`ingresso-api`](../ingresso-api/README.md) | Java 25, Spring Boot, Spring Security, JPA, Flyway | Autenticação JWT, catálogo/gestão de receitas, preparos agendados, favoritos, avaliações, convites e relatório de uso. |
| [`ingresso-web`](../ingresso-web/README.md) | Angular standalone, TypeScript, RxJS | Interface pública e jornadas de CHEF, COZINHEIRO e ADMIN. |

O Angular usa `/api`; em desenvolvimento o proxy encaminha para `localhost:8081`. Em produção, o deploy precisa servir o bundle e encaminhar `/api/` ao backend. Não há módulo agregador.

## Limites de camada

- API: `controller` → interfaces `service` → implementações `service.impl` → `repository`; entidades ficam em `model`.
- `dto` define contratos HTTP e `service.dto` contratos de aplicação. Controllers convertem entre esses contratos; entidades não devem ser expostas na API.
- `config` e `security` implementam autorização no servidor, filtro JWT, CORS e respostas de erro.
- Web: `core` contém sessão, guards genéricos, interceptor e URL da API; features contêm páginas, modelos e data-access; `shared` contém UI reutilizável.
- Rotas Angular são lazy-loaded e guards de papel controlam apenas a navegação. O backend é autoridade de autorização e ownership.

## Fluxos de domínio

1. Cadastro público cria COZINHEIRO; login retorna JWT. A senha é codificada com BCrypt e o segredo JWT vem de `TOKEN_SECRET`.
2. O catálogo público lista apenas receitas publicadas e permite filtros por nome, categoria e tempo máximo.
3. CHEF cria rascunhos e administra suas próprias receitas; ADMIN pode moderar qualquer receita. Publicar exige modo de preparo e ingredientes.
4. COZINHEIRO agenda receitas publicadas. O serviço valida data, porções, limite diário, duplicidade no mesmo horário e intervalos sobrepostos.
5. Preparo só pode transitar por AGENDADO → EM_PREPARO → CONCLUIDO, ou AGENDADO → CANCELADO conforme a janela de cancelamento.
6. Favoritos e avaliações têm unicidade por usuário/receita; avaliação exige preparo concluído.
7. ADMIN convida CHEF com token de uso único vinculado à identidade e prazo de expiração. Relatórios de uso respeitam o perfil e o escopo do CHEF.
8. O QR da receita compartilha a página pública; não é credencial de acesso a evento.

## Persistência e migrações

Flyway é a autoridade do schema e Hibernate valida as entidades. V12 adiciona `categoria_receita`, `receita`, `ingrediente_receita`, `preparo_agendado`, `favorito` e `avaliacao`, constraints de domínio e seed de demonstração. Migrations anteriores não são reescritas.

O banco e classes legadas de eventos/pedidos ainda coexistem com o domínio novo. As rotas antigas são bloqueadas pelo `SecurityConfig`; esses componentes não são parte do fluxo de receitas. H2 em arquivo, proxy Angular e console H2 opt-in são conveniências locais, não configuração de produção.

## Perfis e autorização

- `ADMIN`: moderação, convites e relatório global.
- `CHEF`: gestão de receitas próprias e relatório limitado às próprias receitas.
- `COZINHEIRO`: catálogo autenticado, favoritos, avaliações e preparos próprios.

Há valores e serviços antigos de perfil no schema/código legado por compatibilidade. Cadastro novo e novos endpoints do domínio usam os perfis culinários; o cliente não pode conceder privilégios.

## Restrições observadas

- `tempo_preparo_minutos` tem constraint entre 1 e 1.440; validação de aplicação devolve erro de entrada claro.
- Receitas únicas por autor via nome normalizado; ingredientes têm quantidade positiva.
- Agendamentos verificam ownership e sobreposição e aplicam limite diário; estado é controlado no serviço.
- JWT exige segredo externo. Não armazene senha em texto claro nem trate claims locais como autorização.
- Não há pagamento, reembolso, liquidação financeira, envio real de e-mail ou fluxo de entrada.

Para comandos, endpoints e testes, veja [README raiz](../README.md), [API](../ingresso-api/README.md) e [frontend](../ingresso-web/README.md).
