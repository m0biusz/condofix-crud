# CondoFix CRUD

**Autor:** João Eduardo Panissa  
**Atividade:** Unidade 2 — Implementação da Solução  
**Tecnologias:** Java 21, Spring Boot 3.5.16, MySQL 8.4, Spring Data JPA, Flyway, Swagger/OpenAPI, Maven, HTML, CSS e JavaScript.

Esta entrega implementa o CRUD do núcleo do CondoFix. Há cinco recursos relacionados: **condomínios, unidades, usuários, categorias e chamados**. A interface web responsiva está integrada ao próprio servidor Spring Boot; não exige instalação de Node.js nem outro processo. Em comparação à modelagem anterior, esta implementação usa Java/Spring e MySQL para atender ao enunciado atual. Os documentos anteriores não são modificados.

## Pré-requisitos

- Opção A: Docker com Docker Compose para subir API e MySQL juntos.
- Opção B: JDK 21, Maven 3.6.3+ e MySQL 8.4 já instalados.

## Início rápido com Docker

Na pasta do projeto:

    docker compose up --build -d
    docker compose ps

Na primeira execução, o Maven baixa as dependências e o Flyway cria as tabelas. Aguarde a API iniciar e abra:

- Painel web: http://localhost:8080/
- Swagger UI: http://localhost:8080/swagger-ui.html
- Especificação OpenAPI: http://localhost:8080/v3/api-docs

Para entrar no painel e usar o Swagger, informe as credenciais de **desenvolvimento local** do Compose: usuário **admin**, senha **12345678**. Esta senha é pública e serve somente à demonstração local. No Swagger, clique em **Authorize**. Altere APP_ADMIN_USERNAME, APP_ADMIN_PASSWORD, DB_PASSWORD e MYSQL_ROOT_PASSWORD no ambiente antes de usar dados reais.

### Como usar a interface

1. Entre no painel em http://localhost:8080/ com o usuário administrativo configurado.
2. Cadastre primeiro um **condomínio**, depois **unidades**, **usuários** e **categorias**. Para criar um chamado, é necessário que já exista um condomínio, um autor e uma categoria.
3. Na seção **Chamados**, crie uma solicitação e use **Editar** para atribuir um responsável e avançar sua situação uma etapa por vez. O responsável deve ter perfil **MANUTENCAO** no mesmo condomínio para a etapa **EM_ATENDIMENTO**.
4. Em cada seção, use **Editar** ou **Excluir** na linha do registro. A API pode impedir exclusões de registros ainda vinculados a outros; a interface mostra a mensagem retornada.

O painel mostra totais e chamados recentes. As tabelas exibem 10 registros por página; a busca e o filtro de situação atuam na **página atual**. Os campos de unidades, autores e responsáveis são limitados ao condomínio selecionado. As credenciais permanecem apenas na memória da aba, portanto é preciso entrar novamente após recarregar a página. A interface e a API compartilham a mesma origem; não há configuração de CORS ou etapa de build do frontend.

Para validar um ciclo completo de **criar, ler, atualizar e excluir** os cinco recursos (também no Git Bash do Windows), execute o script após subir o Compose. Ele aguarda até dois minutos pela API antes de iniciar o teste:

    bash scripts/smoke.sh

Após alterar `compose.yaml`, execute `docker compose up -d --force-recreate api` para aplicar a nova senha sem apagar os dados. Para encerrar preservando o banco: docker compose down. Para zerar os dados locais de teste: docker compose down -v (isso remove o volume do MySQL).

## Execução com Maven e MySQL local

Crie um banco e um usuário no MySQL:

    CREATE DATABASE condofix CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
    CREATE USER 'condofix'@'localhost' IDENTIFIED BY 'uma-senha-forte';
    GRANT ALL PRIVILEGES ON condofix.* TO 'condofix'@'localhost';

Configure as variáveis de ambiente antes de iniciar (o arquivo .env.example lista os nomes; ele não é carregado automaticamente pelo Maven):

    export DB_URL='jdbc:mysql://localhost:3306/condofix?serverTimezone=UTC'
    export DB_USER='condofix'
    export DB_PASSWORD='uma-senha-forte'
    export APP_ADMIN_USERNAME='admin'
    export APP_ADMIN_PASSWORD='12345678'
    mvn clean test
    mvn spring-boot:run

O Flyway executa src/main/resources/db/migration/V1__initial_schema.sql; o Hibernate usa ddl-auto: validate para verificar o esquema. Senhas não são gravadas no código nem no banco de usuários do domínio.

## Endpoints

| Recurso | Criar | Listar | Buscar | Atualizar | Excluir |
| --- | --- | --- | --- | --- | --- |
| Condomínios | POST /api/condominios | GET /api/condominios | GET /api/condominios/{id} | PUT /api/condominios/{id} | DELETE /api/condominios/{id} |
| Categorias | POST /api/categorias | GET /api/categorias | GET /api/categorias/{id} | PUT /api/categorias/{id} | DELETE /api/categorias/{id} |
| Unidades | POST /api/unidades | GET /api/unidades | GET /api/unidades/{id} | PUT /api/unidades/{id} | DELETE /api/unidades/{id} |
| Usuários | POST /api/usuarios | GET /api/usuarios | GET /api/usuarios/{id} | PUT /api/usuarios/{id} | DELETE /api/usuarios/{id} |
| Chamados | POST /api/chamados | GET /api/chamados | GET /api/chamados/{id} | PUT /api/chamados/{id} | DELETE /api/chamados/{id} |

As listagens são paginadas: ?page=0&size=20&sort=id,asc. No Swagger, o campo `sort` é texto opcional: use `id,asc` ou deixe vazio. Criações retornam **201** e cabeçalho Location; exclusões retornam **204**. Ausências retornam **404**, dados inválidos **400**, e duplicidade ou exclusão de registro ainda referenciado **409**. O MySQL preserva as chaves estrangeiras.

### Exemplo: abrir chamado

Cadastre antes um condomínio, uma categoria e um usuário do mesmo condomínio. Substitua os IDs pelos retornados:

    curl -u admin:12345678 \
      -H 'Content-Type: application/json' \
      -d '{"condominioId":1,"categoriaId":1,"autorId":1,"titulo":"Vazamento","descricao":"Agua no corredor do bloco A","localTexto":"Corredor bloco A","prioridadeSugerida":"ALTA"}' \
      http://localhost:8080/api/chamados

Ao abrir, o chamado inicia como ABERTO, PRIVADO e com prioridade efetiva NORMAL. No PUT, todos os campos do corpo de atualização são obrigatórios, exceto unidadeId e responsavelId. O status avança uma etapa por vez: ABERTO → EM_ANALISE → EM_ATENDIMENTO → RESOLVIDO → ENCERRADO. O autor e o condomínio originais não mudam. O responsável, quando informado, precisa ser um usuário MANUTENCAO do mesmo condomínio.

## Estrutura e testes

- domain/: entidades JPA e enumeradores.
- repository/: repositórios Spring Data JPA.
- service/: validação de relações e regras do chamado; transações.
- api/: controladores REST, DTOs validados e respostas de erro.
- config/: autenticação HTTP Basic e metadados OpenAPI.
- src/main/resources/static/: painel web responsivo, formulários e consumo da API.
- src/test/: testes unitários do serviço com JUnit 5 e Mockito.
- scripts/smoke.sh: ciclo HTTP real de CRUD, para executar após a API subir.

Rode mvn clean test para os testes unitários e mvn clean package para produzir target/condofix-crud-1.0.0.jar. O script de smoke exige API e MySQL ativos, além de curl e Python 3.

**Verificação prática:** no Windows, o ciclo HTTP real de CRUD nos cinco recursos passou, a interface criou/editou/excluiu uma categoria, a listagem no Swagger retornou 200, e `docker compose build --no-cache api` concluiu `mvn clean package`. Um registro permaneceu acessível após reiniciar API e MySQL. Após atualizar o código, repita o build e o teste de fumaça para conferir os ajustes.

## Apresentação da atividade (A1)

- [Slides CondoFix em PowerPoint](docs/apresentacao/CondoFix_Apresentacao_UNOESC.pptx)
- [Roteiro de 10 minutos e demonstração do CRUD](docs/apresentacao/ROTEIRO_APRESENTACAO.md)

A apresentação cobre o problema, a arquitetura, o banco, a interface, os testes, o CRUD ao vivo, os desafios e os próximos passos. O vídeo com tela, câmera e microfone deve ser gravado pelo apresentador e publicado na atividade da UNOESC.

## Escopo desta entrega

A modelagem completa do CondoFix também prevê comentários, anexos, histórico, notificações, relatórios e autenticação individual dos três perfis. **Esses recursos não estão implementados nesta atividade de CRUD.** Os perfis MORADOR, SINDICO e MANUTENCAO são dados de domínio; a API usa apenas uma conta administrativa de demonstração via HTTP Basic. Não a exponha publicamente sem HTTPS e sem implementar controle de acesso por condomínio para cada usuário.

## Referências técnicas

- Spring Boot 3.5: https://docs.spring.io/spring-boot/3.5/
- Configuração de banco no Spring: https://docs.spring.io/spring-boot/3.5/reference/data/sql.html
- Compatibilidade springdoc com Spring Boot: https://springdoc.org/v2/
