# CondoFix — roteiro de apresentação (10 minutos)

**Apresentador:** João Eduardo Panissa  
**Entrega:** Projeto Integrador, Unidade 2 — Implementação da Solução

Este roteiro acompanha os sete slides de `CondoFix_Apresentacao_UNOESC.pptx`. Na apresentação, compartilhe a tela e mantenha câmera e microfone ligados. Grave a fala e a demonstração real para publicar o vídeo na seção da atividade da UNOESC.

| Etapa | Duração | Acumulado |
| --- | ---: | ---: |
| 1. Abertura | 0:15 | 0:15 |
| 2. Problema e proposta | 0:55 | 1:10 |
| 3. Arquitetura | 1:05 | 2:15 |
| 4. Banco de dados | 0:55 | 3:10 |
| 5. Interface, código e testes | 0:50 | 4:00 |
| 6. CRUD ao vivo | 5:20 | 9:20 |
| 7. Desafios e próximos passos | 0:40 | 10:00 |

## Antes de gravar

1. Abra o Docker Desktop. No Git Bash, entre na pasta do repositório e inicie os serviços:

   ```bash
   cd ~/Desktop/condofix-crud
   docker compose up -d
   docker compose ps
   ```

2. Confirme que `mysql` está **healthy**, a API está **running** e `http://localhost:8080/` abre. Faça login antes de iniciar a gravação para não perder tempo. Para a demonstração local, as credenciais padrão estão no README do projeto.
3. Abra em abas separadas o painel, `http://localhost:8080/swagger-ui.html` e o Git Bash. Deixe a apresentação em tela cheia. Tenha uma categoria nova ainda não cadastrada para usar no exemplo, como `Demo manutenção 1`.
4. Ative a gravação da tela com câmera e microfone. Faça um ensaio cronometrado. Se o sistema não estiver pronto, resolva o problema antes de gravar.

## Fala sugerida por slide

### 1. Abertura — 0:15

“Sou João Eduardo Panissa e este é o CondoFix, uma aplicação para organizar cadastros e chamados de manutenção em condomínios. Vou explicar a arquitetura e depois demonstrar o CRUD funcionando.”

### 2. Problema e proposta — 0:55

“Solicitações feitas por mensagens ou planilhas podem se perder. Fica difícil saber qual unidade relatou o problema, quem atende e em que etapa está o chamado. O CondoFix reúne condomínios, unidades, usuários, categorias e chamados em uma interface única. Os perfis de morador, síndico e manutenção constam nos cadastros. Nesta entrega, a entrada no sistema usa uma conta administrativa local de demonstração.”

### 3. Arquitetura — 1:05

“A interface é feita com HTML, CSS e JavaScript e é servida pelo próprio Spring Boot. Ela chama a API REST. Os controladores recebem as requisições, o serviço aplica validações e regras, e os repositórios JPA acessam o MySQL. O Flyway cria as tabelas. O Maven gerencia as dependências, compila e roda os testes; o Docker Compose inicia a API e o banco. O acesso de demonstração à API usa HTTP Basic.”

### 4. Banco de dados — 0:55

“O banco tem cinco tabelas principais. Um condomínio tem unidades e usuários. A categoria classifica o chamado. Cada chamado aponta para um condomínio, uma categoria e um autor, podendo ter unidade e responsável. Chaves estrangeiras impedem vínculos inválidos. O serviço também verifica, por exemplo, se o usuário e a unidade pertencem ao mesmo condomínio do chamado.”

### 5. Interface, código e testes — 0:50

“O painel tem formulários, listagens, edição e exclusão, além de um resumo dos chamados. O código separa controladores, DTOs, serviço, repositórios e entidades. Há quatro testes unitários. O projeto ainda oferece documentação Swagger e um script que executa o CRUD real dos cinco recursos por HTTP.”

### 6. Demonstração prática — 5:20

Saia dos slides com o compartilhamento ativo. Fale enquanto executa:

| Tempo nesta etapa | Ação na tela | O que explicar |
| --- | --- | --- |
| 0:00–0:35 | Mostre o painel e abra **Categorias**. | “Aqui estão o resumo e os módulos.” |
| 0:35–1:35 | Clique **Nova categoria**, cadastre `Demo manutenção 1` com descrição `Instalações prediais` e salve. | “Esta é a operação **Create**.” |
| 1:35–2:10 | Localize a categoria na lista e mostre os campos. | “A listagem recuperou o registro do MySQL: **Read**.” |
| 2:10–3:05 | Clique **Editar**, altere a descrição para `Instalações elétricas` e salve. | “A descrição foi atualizada: **Update**.” |
| 3:05–3:45 | Clique **Excluir**, confirme e mostre que ela saiu da lista. | “O registro foi removido: **Delete**.” |
| 3:45–4:20 | Passe por **Condomínios**, **Unidades**, **Usuários** e **Chamados**. | “Os demais cadastros seguem a mesma estrutura; chamados validam os vínculos e o status.” |
| 4:20–4:50 | No Swagger, execute `GET /api/categorias` sem `sort` ou com `id,asc`. | “A API tem documentação navegável e permite testar os endpoints.” |
| 4:50–5:20 | No Git Bash, rode `bash scripts/smoke.sh` e mostre a frase de sucesso. | “O script valida criar, listar, consultar, atualizar e excluir nos cinco recursos.” |

Se o nome da categoria já existir, use outro nome exclusivo. A categoria do exemplo não deve estar vinculada a chamados, pois o banco impede a exclusão de registros referenciados.

### 7. Desafios e próximos passos — 0:40

“O principal desafio foi manter coerentes os vínculos de cada condomínio e controlar as etapas do chamado. Também ajustei os testes HTTP no Git Bash e o parâmetro de ordenação do Swagger. Como evolução, eu incluiria login individual e permissões por perfil, comentários e anexos nos chamados, além de notificações e relatórios. O código e as instruções estão no GitHub. Obrigado.”

## Entrega

- Apresente os slides e grave a demonstração com **tela compartilhada, câmera e microfone abertos**.
- Publique na atividade da UNOESC a apresentação e o vídeo gravado. O arquivo de slides e este roteiro estão no GitHub; o vídeo precisa ser produzido por você.
- Se quiser adicionar o vídeo ao GitHub depois, use um arquivo compatível com o limite da plataforma ou publique um link para a gravação em `docs/apresentacao/README.md` após a gravação.

**Repositório do projeto:** https://github.com/m0biusz/condofix-crud
