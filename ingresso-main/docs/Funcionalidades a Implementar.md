# Funcionalidades e estado do produto

Esta página descreve o escopo de receitas atualmente disponível; não representa backlog do marketplace anterior.

## Implementado

- Autenticação JWT e cadastro público de COZINHEIRO.
- Catálogo público de receitas com busca, categoria, tempo máximo, paginação e detalhe.
- Gestão de receita por CHEF/ADMIN, publicação e inativação com validação e ownership.
- Ingredientes, categorias e limite de preparo entre 1 e 1.440 minutos.
- Agendamento, histórico, cancelamento e transições de estado para COZINHEIRO.
- Favoritos e avaliações de receitas após preparo concluído.
- Convites administrativos para CHEF e relatório de uso com escopo.
- QR Code que aponta para a página pública da receita.
- Interface Angular, testes de API e frontend e migrations Flyway.

## Fora do escopo culinário

Pagamento/reembolso, comissões, check-in de ingresso, scanner offline, staff de evento, setores/assentos, e-mail de ticket e relatórios financeiros não têm equivalente e não são oferecidos pelo produto. Componentes legados de implementação e tabelas de migrations anteriores ainda podem existir no repositório/banco, mas suas rotas não integram o fluxo ativo.

## Próximos passos de validação

- Ampliar testes de unidade para favoritos, avaliações, filtros e todos os casos-limite de agendamento.
- Planejar a remoção física dos componentes e tabelas legados quando houver política definida para bancos já migrados.
- Revisar dependências do frontend e alertas de auditoria sem aplicar atualizações incompatíveis automaticamente.

Os critérios funcionais estão em [docs/specs](specs/) e os comandos em [README raiz](../README.md).
