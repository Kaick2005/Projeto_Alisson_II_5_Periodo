# Especificação: Caderno de Receitas

## Perfis e permissões

- Visitantes consultam receitas PUBLICADAS e podem cadastrar conta.
- Cadastro público sempre cria COZINHEIRO. ADMIN concede CHEF somente por convite vinculado ao e-mail, de uso único e com expiração.
- CHEF cria, edita, publica e inativa receitas próprias. ADMIN pode operar sobre qualquer receita e consultar o relatório global.
- COZINHEIRO agenda e consulta seus próprios preparos, favorita receitas e avalia após concluir um preparo.
- Guards no navegador são conveniência; todas as permissões e verificações de ownership são aplicadas pela API.

## Receita

- `nome` obrigatório com 3–120 caracteres; `tempoPreparoMinutos` inteiro obrigatório entre 1 e 1.440 inclusive.
- Um autor não pode ter nomes duplicados após normalização de caixa e acentos.
- Receita contém de 1 a 50 ingredientes, sem repetição na receita, com quantidade positiva e unidade.
- Estados: RASCUNHO, PUBLICADA e INATIVA. Publicação exige modo de preparo não vazio e ao menos um ingrediente.
- Inativar é exclusão lógica. Receita inativa não aparece no catálogo e não aceita novos preparos.
- Receita com preparo ativo não pode ser removida fisicamente.

## Agendamento e execução

- Só receita PUBLICADA pode ser agendada. O início deve ser futuro e porções devem estar entre 1 e 100.
- O período ocupa `tempoPreparoMinutos` desde o horário inicial. O mesmo COZINHEIRO não pode ter preparos ativos sobrepostos; conflito retorna 409.
- Máximo de cinco preparos AGENDADOS por COZINHEIRO no mesmo dia; não se agenda a mesma receita duas vezes para o mesmo instante.
- Cancelamento é permitido somente no estado AGENDADO e até 60 minutos antes do início; violações retornam erro de conflito/regra.
- Transições válidas: AGENDADO → EM_PREPARO → CONCLUIDO e AGENDADO → CANCELADO.
- Um COZINHEIRO não acessa preparos de outra pessoa; a resposta pode ser 403 ou 404 conforme a regra de endpoint.

## Favoritos, avaliações e relatório

- Favoritos têm unicidade por par COZINHEIRO/receita.
- Uma única avaliação de 1 a 5 por COZINHEIRO/receita, permitida somente depois de preparo CONCLUIDO.
- O relatório informa receitas mais agendadas, totais por status e tempo total de preparo; CHEF vê dados das próprias receitas, ADMIN vê o todo.

## HTTP e apresentação

- Prefixo da API: `/api`. Catálogo: `GET /receitas`, `GET /receitas/{id}` com filtros nome, categoria, tempoMax e paginação.
- Gestão: `POST /receitas`, `PUT /receitas/{id}`, `PATCH /receitas/{id}/publicar`, `PATCH /receitas/{id}/inativar`, `GET /chef/receitas`.
- Preparos: `POST/GET /preparos`, `GET /preparos/{id}`, `PATCH /preparos/{id}/cancelar|iniciar|concluir`.
- A API retorna 400 para validação, 401 para falta de autenticação, 403 para proibição, 404 para recurso ausente e 409 para conflito de domínio.
- Textos e mensagens da interface são em português; erros úteis da API devem ser apresentados ao usuário.

## Fora de escopo

Não há cobrança, reembolso, liquidação financeira, QR para controle de entrada, modo offline, staff, assentos/setores nem entrega de ingresso por e-mail. O QR da receita apenas aponta para sua página pública.

## Critérios de aceite mínimos

- Aceitar tempo 1 e 1.440; rejeitar 0 e 1.441 com erro 400.
- Rejeitar nome duplicado para o mesmo autor após normalização.
- Aceitar agendamento válido; rejeitar receita não publicada, conflito de horário e sexto preparo diário.
- Permitir cancelamento dentro da janela e bloquear cancelamento com menos de 60 minutos ou em outro estado.
- Rejeitar transições de estado inválidas e acesso a dados de outro usuário.
- Rejeitar COZINHEIRO ao criar receita e CHEF ao editar receita alheia; permitir ADMIN conforme o escopo.
- Validar login/JWT, cadastro sempre COZINHEIRO e tratamento de erros HTTP.
