# Petshop 2026 - entrega integrada das aulas 00 a 17

**Aluno: Vinicius Portela Nunes de Oliveira**

## Tema e procedência

O sistema reúne banho e tosa e a loja de um petshop. Rações, shampoos, coleiras e acessórios possuem grupo, fornecedor, estoque e preço; são vendidos por colaboradores a clientes. Tutores e pets participam dos atendimentos de banho e tosa. O cadastro de tutor é um contato operacional; o cadastro fiscal de pessoa/cliente é separado e não há sincronização automática entre ambos nesta versão.

O módulo `com.curso.petshop.loja` e seus testes derivam da referência didática de Jefferson Ar Passerini, https://github.com/jeffersonarpasserini/suporteos2026, adaptada para a aplicação petshop. Não são apresentados como código original do aluno. O núcleo de tutores, pets e atendimentos foi preservado e integrado à mesma política de segurança e ao mesmo banco. Materiais históricos do professor continuam como referência, não como respostas do aluno.

## Mapa das aulas

| Aula | Entrega e evidência no projeto |
|---|---|
| 00 | Git, README, histórico e backup anterior à integração |
| 01 | Java 21, Maven Wrapper, configuração por ambiente |
| 02 | Tema petshop documentado e aplicação Spring Boot |
| 03 | Entidades Tutor, Pet, Atendimento e domínio da loja; testes sem Spring |
| 04 | PostgreSQL, profiles, Liquibase e Hibernate validate |
| 05 | Repositories, services, transações e teste de rollback |
| 06 | Evolução com observações no atendimento e migrações incrementais da loja |
| 07 | DTOs, mappers, erros HTTP e coleção Postman |
| 08 | CRUD de produtos/grupos, inativação, entradas/saídas, filtros e paginação |
| 09 | OpenAPI, Swagger UI e teste do contrato, incluindo rotas de pets |
| 10 | Pessoa, Cliente e Colaborador por composição, Venda/ItemVenda e preço histórico |
| 11 | Locks PostgreSQL no estoque e conclusão de atendimento; suíte concorrente |
| 12 | Contas, hash BCrypt, alteração de senha; Basic é etapa histórica substituída por JWT |
| 13 | Login, JWT assinado e Resource Server |
| 14 | OPERADOR/ADMINISTRADOR, bootstrap controlado, 401 e 403 |
| 15 | JaCoCo, limites de 70% de linhas e 40% de branches, ciclo RED/GREEN/REFACTOR |
| 16 | Refresh opaco, hash, rotação, revogação, logout e teste de conta bloqueada |
| 17 | Bloqueio temporário, auditoria administrativa e duas falhas simultâneas |

Não foram fabricados commits retroativos de aulas. Esta entrega é uma integração atual; as tags antigas não comprovam execução incremental de todas as aulas.

## Domínio, contrato e decisões das aulas 08 a 11

Produto da loja mantém código imutável. Descrição, preço, mínimo e relacionamentos podem ser alterados por PUT. Saldo muda apenas por POST de entrada/saída ou finalização de venda: repetir a operação muda o saldo, portanto não é idempotente. PUT substitui os campos editáveis e é idempotente. DELETE remove um cadastro sem vínculos; caso exista uso, retorna 409. Inativar preserva o histórico e é preferível quando houve uso comercial. Campos inválidos retornam 400; ID ausente, 404; duplicidade e vínculos impeditivos, 409.

Filtros de descrição, status, grupo, fornecedor e estoque mínimo são executados no banco; paginação evita carregar todo o catálogo. Ordenação é validada. A documentação interativa fica desativada no profile prod. A divergência identificada na integração foi o título OpenAPI antigo: configuração e teste foram corrigidos para Petshop. Geração automática não comprova regras transacionais ou permissões; por isso há testes HTTP e de segurança.

```mermaid
erDiagram
 Pessoa ||--o| Cliente : papel
 Pessoa ||--o| Colaborador : papel
 Pessoa ||--o| ContaAcesso : identidade
 Cliente ||--o{ Venda : compra
 Colaborador ||--o{ Venda : atende
 Venda ||--o{ ItemVenda : contem
 Produto ||--o{ ItemVenda : referencia
 GrupoProduto ||--o{ Produto : classifica
 Tutor ||--o{ Pet : possui
 Pet ||--o{ Atendimento : recebe
```

Composição permite que uma pessoa seja cliente e colaborador sem duplicar identidade ou forçar herança exclusiva. CPF/CNPJ têm dígitos verificadores, mas isso não comprova existência civil. ItemVenda guarda quantidade e preço histórico. Finalizar venda coordena estado e baixa de todos os itens numa transação; falha no último produto desfaz tudo. Produto e venda fazem sentido neste tema porque o petshop vende rações e acessórios, além de prestar serviços.

Concorrência: duas compras de quatro pacotes sobre saldo cinco não podem ambas concluir. T1 bloqueia o produto, verifica cinco, baixa quatro e confirma; T2 espera, lê um e é rejeitada. PESSIMISTIC_WRITE protege no PostgreSQL inclusive com múltiplas instâncias; synchronized protegeria só uma JVM. Produtos são bloqueados por ID crescente para reduzir deadlocks. Lock otimista exigiria versão e tratamento de retry; foi preferido lock pessimista para transações curtas de caixa. Ainda há risco de espera/deadlock em fluxos futuros com outra ordem de recursos. O lock não exige coluna nova. A conclusão de banho e tosa também adquire lock antes de verificar o estado, evitando duas conclusões concorrentes.

## Matriz e justificativa de autorização (aulas 12 a 14)

| Operação | Anônimo | Operador | Administrador |
|---|---|---|---|
| Health/documentação dev/login/refresh/logout | Permitido conforme contrato | Permitido | Permitido |
| Tutores, pets, atendimentos e operação da loja | 401 | Permitido | Permitido |
| Criar contas, mudar perfis/status, exclusões | 401 | 403 | Permitido |
| Consultar auditoria | 401 | 403 | Permitido |

O petshop possui dois perfis porque o atendimento de balcão e a administração têm responsabilidades distintas. O operador registra tutores, pets, atendimentos, produtos e vendas, atividades necessárias ao funcionamento diário. O administrador também pode executar essas operações, mas assume a gestão de contas, permissões e exclusões. Concentrar essas ações no perfil administrativo reduz o risco de um funcionário remover cadastros usados por colegas ou conceder a si mesmo privilégios indevidos. Perfil de acesso não equivale à função profissional: um colaborador pode trabalhar no banho e tosa sem precisar administrar usuários.

A cadeia HTTP exige um token válido antes de encaminhar requisições protegidas. Os perfis vêm de claims assinados pelo servidor e são convertidos em authorities; não são aceitos do corpo de uma requisição comum de login. O service do petshop e as operações administrativas sensíveis também verificam autorização, protegendo chamadas que não passem pelo mesmo controller. Essa segunda verificação não substitui a configuração HTTP: ambas precisam permanecer coerentes e ser cobertas por testes.

Ausência ou invalidade da credencial resulta em 401. Um operador autenticado tentando ler auditoria recebe 403, pois identidade válida não significa autorização suficiente. Esconder um botão no cliente não protegeria a API. A criação inicial do administrador usa configuração de ambiente, com execução controlada e desativada por padrão. Depois do primeiro provisionamento, a opção deve ser desligada. Nenhuma senha real deve entrar no Git ou em exemplos da documentação.

JWT reduz consultas para validar cada requisição, mas introduz uma limitação importante: mudanças de perfil ou bloqueio de conta não alteram tokens já emitidos. O token permanece utilizável até sua expiração, salvo mecanismo adicional de revogação em cada acesso, não adotado aqui. O refresh consulta o estado atual da conta e impede novas renovações quando ela é bloqueada. Os testes verificam tanto acesso permitido quanto negado; cobertura numérica isolada não comprova segurança.

Esse desenho é adequado à demonstração de uma equipe pequena, mas não implementa autorização por unidade, proprietário do pet ou organização. Todos os operadores autorizados podem acessar os cadastros operacionais. Uma implantação real exigiria revisar esse escopo, usar HTTPS, proteger o armazenamento de tokens no cliente e definir política de retenção dos registros de auditoria.

```mermaid
sequenceDiagram
 Cliente->>API: login e senha
 API->>Protecao: consultar bloqueio
 API->>Conta: verificar hash BCrypt e estado
 API-->>Cliente: access JWT + refresh opaco
 Cliente->>API: Bearer JWT /api/pets
 API->>Service: OPERADOR ou ADMINISTRADOR
 Service-->>Cliente: 200
 Cliente->>API: OPERADOR /api/auditoria-seguranca
 API-->>Cliente: 403
```

## Testes, tokens e ameaças (aulas 15 a 17)

O portão JaCoCo exige 70% de linhas e 40% de branches, mantendo o mínimo didático sem excluir entidades petshop da medição. A estratégia inclui domínio, service com Mockito, PostgreSQL, MockMvc, autorização e concorrência. O teste adicional baseado em risco verifica observações com 501 caracteres mesmo fora da API: o oráculo é o limite público de 500, não um cálculo copiado da implementação. RED falhou por ausência da exceção; GREEN passou com a validação; REFACTOR extraiu a validação para método privado mantendo o comportamento. Logs sanitizados acompanham a entrega.

No Postman, access e refresh ficam em variáveis locais de execução; não exportar valores reais. Para um cliente web futuro, access em memória e refresh em cookie HttpOnly/Secure exigiriam revisão de CSRF e do contrato. Nesta API, refresh é enviado no corpo e armazenado no servidor apenas como hash. Access dura 30 minutos; refresh vence após 30 minutos inativo ou oito horas absolutas, limitando uma sessão ao turno do caixa. Logout impede renovar, mas não revoga imediatamente o JWT já emitido. Rotação detecta replay e revoga a família; duas renovações disputam lock e a reutilização pode invalidar também a sessão recém-renovada. Clientes devem serializar renovações.

Para a equipe pequena do petshop, cinco falhas numa janela de quinze minutos toleram erros de digitação sem permitir tentativas ilimitadas. Bloqueio de quinze minutos limita indisponibilidade ao atendente. Esses valores são configuráveis e precisariam ser medidos antes de produção, pois o invasor também pode provocar bloqueios. Falhas 1 a 4 registram LOGIN_FALHA; a quinta também ativa bloqueio. Login correto durante bloqueio não o contorna. A resposta externa é genérica, inclusive para conta inexistente. O teste concorrente inicia três falhas e duas transações simultâneas: espera cinco falhas, não quatro, e apenas um evento de bloqueio.

| Ameaça no petshop | Controle | Evidência | Risco residual |
|---|---|---|---|
| Adivinhação de senha do caixa | Janela e bloqueio persistentes | ProtecaoAutenticacaoApiTest | Spraying distribuído |
| Reutilização de refresh roubado | Hash, rotação e família | CicloTokenApiTest | Access válido até expirar |
| Operador consultando auditoria | RBAC HTTP e service | SegurancaPetshopTest | Conta admin comprometida |
| Duas falhas perdidas no contador | Upsert e lock | FalhasConcorrentesTest | Carga excessiva e espera |
| Venda acima do estoque | Locks ordenados e transação | Suíte concorrente de estoque | Deadlocks em novos fluxos |
| Orientação longa fora do controller | Regra de domínio | ObservacoesTest | Conteúdo semântico não validado |

Brute force tenta muitas senhas numa conta; credential stuffing reutiliza pares vazados; spraying tenta poucas senhas em muitas contas. O bloqueio por hash de login não resolve spraying. Controles complementares seriam limitação por origem, MFA administrativo e alertas agregados. A retenção deveria remover proteções antigas desbloqueadas por política definida, sem apagar automaticamente eventos de auditoria. Não há rotina destrutiva de limpeza automática nesta entrega.
