# Objetivo do Sistema

O sistema oferece um caderno digital para descobrir, publicar e organizar receitas culinárias. O produto inclui catálogo público, autoria por CHEF, agendamento de preparos por COZINHEIRO, favoritos, avaliações e relatórios de uso.

## Atores

| Perfil | Responsabilidade |
| --- | --- |
| Visitante | Consultar receitas publicadas, pesquisar e criar conta. |
| COZINHEIRO | Agendar preparos, acompanhar estados, favoritar e avaliar receitas concluídas. |
| CHEF | Criar, editar, publicar e inativar receitas próprias. |
| ADMIN | Moderar receitas, conceder perfil CHEF por convite e consultar relatório global. |

## Resultados esperados

- Tornar receitas pesquisáveis por nome, categoria e tempo máximo de preparo.
- Garantir consistência do cadastro de receitas e ingredientes.
- Evitar que preparos do mesmo COZINHEIRO se sobreponham ou excedam o limite diário.
- Manter histórico e transições de preparo sob controle do servidor.
- Restringir a gestão de receitas por ownership e papel.
- Compartilhar uma página pública da receita por QR Code.

## Limites

Este sistema não agenda eventos, não vende ingressos e não movimenta dinheiro. Pagamento/reembolso, operação de entrada, modo offline, staff, assentos/setores e entrega de ticket por e-mail foram removidos por não terem correspondência com o domínio culinário. Relatórios medem uso, não faturamento, comissão ou repasse.

Consulte [regras completas e execução](../README.md) e [arquitetura observada](Arquitetura%20do%20Sistema.md).
