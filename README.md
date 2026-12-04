# Petshop 2026 - Loja, pets e banho e tosa

**Autor: Vinicius Portela Nunes de Oliveira**

Projeto temático das aulas 00 a 17: tutores, pets, atendimentos, loja de rações/acessórios, estoque, vendas, autenticação JWT e auditoria.

## Entrega
Leia [o mapa das aulas, decisões e atividades](docs/ENTREGA-AULAS-00-17.md). O módulo de loja e segurança é uma adaptação atribuída da referência didática de [Jefferson Ar Passerini](https://github.com/jeffersonarpasserini/suporteos2026), commit 5625f85ef3108ef18277d08ad81ad1106352f363. O núcleo petshop foi preservado e integrado. Não foram fabricadas tags retroativas de aulas.

## Requisitos e configuração
Java 21, PostgreSQL 17 e Maven Wrapper. Use bancos exclusivos do petshop, nunca o banco do Catálogo de Cursos.
1. Crie petshop2026_dev e petshop2026_test, conforme scripts/criar-bancos.sql, ajustando o usuário local.
2. Copie .env.example para .env. Configure DB_DEV_URL/USERNAME/PASSWORD e DB_TEST_URL/USERNAME/PASSWORD.
3. Gere JWT_SECRET aleatório de pelo menos 32 bytes em Base64. Nunca versione a chave ou use a chave dos testes em desenvolvimento/produção.
4. Em banco vazio, configure INITIAL_ADMIN_NAME, EMAIL, CPF fictício válido para demonstração, LOGIN e PASSWORD. Ative INITIAL_ADMIN_ENABLED=true somente no primeiro provisionamento; depois retorne para false.
5. Inicie: `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"`.
6. Saúde: http://localhost:8080/api/health. Swagger: http://localhost:8080/swagger-ui.html. OpenAPI: /v3/api-docs.

Geração da chave no PowerShell:
```powershell
[Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
```
Não divulgue o resultado. No profile prod, a documentação interativa e o documento OpenAPI ficam desativados.

## Demonstração no Postman
Importe **postman/Petshop-Completo.postman_collection.json**. Configure adminLogin/adminPassword localmente com o administrador provisionado. Execute as pastas na ordem: autenticação e perfis, loja, vendas, tokens/auditoria e, ao final, tutores, pets e banho e tosa. Não exporte valores preenchidos de senhas ou tokens. A coleção antiga de banho e tosa foi preservada como histórico; agora suas rotas exigem Bearer Token.

## Testes
```powershell
.\mvnw.cmd clean verify
```
O profile test usa DB_TEST_* e uma chave JWT descartável exclusiva dos testes. Não aponte testes ao banco de produção. O build exige 70% de cobertura de linhas e 40% de branches. Relatório em target/site/jacoco/index.html; os testes cobrem domínio, integração PostgreSQL, API, permissões, rollback, tokens e concorrência. Evidências sanitizadas ficam em docs/evidencias.

## Rotas e acesso
- /api/tutores, /api/pets, /api/atendimentos e PATCH /api/atendimentos/{id}/concluir.
- /api/grupos-produtos e /api/produtos: cadastro, consulta, alteração, exclusão, status, filtros, paginação e entradas/saídas de estoque.
- /api/pessoas, /api/clientes, /api/colaboradores, /api/fornecedores e /api/vendas.
- /api/autenticacao/login, /refresh, /logout e /logout-todos.
- /api/contas-acesso e /api/auditoria-seguranca.

OPERADOR atende e opera a loja. ADMINISTRADOR também gerencia contas, perfis, exclusões e auditoria. Ausência de autenticação retorna 401; falta de permissão, 403. DTOs evitam ciclos JSON. Segredos não são gravados na auditoria. Logout revoga refresh, não JWT já emitido.

## Compatibilidade e limites
As migrações antigas de tutor/pet/atendimento não foram alteradas; a loja foi acrescentada ao master. Os bancos antigos continuam preservados. Backup do estado anterior: branch backup/petshop-antes-aula17. A versão de produtos anterior ao petshop também permanece em backup/produtos-2026-09-17.

Tutor operacional e Pessoa fiscal são cadastros distintos. Não há integração de pagamentos, agenda por profissional, MFA ou autorização por proprietário. A referência é didática; implantação pública exige HTTPS, gestão de segredos, retenção e controles complementares. Não há frontend nesta entrega.
