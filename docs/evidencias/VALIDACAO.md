# Validação da entrega — 03/12/2026

Autor: Vinicius Portela Nunes de Oliveira.

## Build e testes

Comando executado: `./mvnw.cmd clean verify`, Java 21 e PostgreSQL 17 em banco de testes separado.

- 117 testes executados; nenhuma falha, erro ou teste ignorado.
- Resultado: BUILD SUCCESS.
- JaCoCo: 79,47% das linhas e 54,32% dos branches.
- Limites exigidos: 70% das linhas e 40% dos branches; ambos atendidos.
- Migrações: 43 changesets, incluindo os quatro changesets originais do petshop.

## Coleção Postman contra a API real

Coleção: `postman/Petshop-Completo.postman_collection.json`, executada pelo Newman contra o JAR gerado, profile dev, porta 8089 e banco PostgreSQL novo e isolado.

- 74 requisições executadas.
- 153 asserções executadas; nenhuma falhou.
- Duração da coleção: 10,6 segundos.
- Inclui login, permissões, loja, estoque, vendas, integridade histórica, tokens, auditoria, tutor, pet e atendimento.
- As verificações de exclusão histórica utilizam o token administrativo, para alcançar a regra de integridade (409) após a autorização.
- O arquivo `openapi.json` foi obtido da API em execução. A porta 8089 nele registrada pertence à validação; o padrão de desenvolvimento é 8080.

O Newman executa os scripts da coleção; esta evidência não representa uma execução manual da interface do Postman. Credenciais aleatórias foram fornecidas apenas ao processo e não foram exportadas. A API e o servidor temporário de validação foram encerrados ao terminar.

## Ciclo TDD

O teste de observações com 501 caracteres falhou inicialmente porque nenhuma exceção era lançada (vermelho). A validação de tamanho em Atendimento tornou o teste aprovado (verde). A regra foi extraída para um método auxiliar (refatoração), e a suíte completa acima passou após a alteração.

Os relatórios detalhados são regenerados em `target/surefire-reports` e `target/site/jacoco` pelo comando de build; não são versionados. Esta evidência resume a execução real e não contém senhas, tokens ou dados pessoais de demonstração.
