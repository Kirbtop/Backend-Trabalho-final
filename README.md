
# Plataforma de Avaliação e Catálogo de Jogos

## 1. Tema do Projeto

Desenvolvimento de uma plataforma web para catálogo e avaliação de jogos eletrônicos, permitindo que usuários consultem jogos, visualizem informações, registrem avaliações e compartilhem suas opiniões com outros jogadores.

## 2. Integrantes

- Gabriela Gorrese
- Kaio Souza Cadorin
- Paulocesar Galdino
- Vinícius Nunes

## 3. Problema

Atualmente, muitos jogadores procuram informações sobre jogos em diferentes sites e plataformas, dificultando a comparação de títulos e a consulta de avaliações.

O projeto busca resolver esse problema por meio de uma plataforma centralizada, na qual os usuários possam encontrar informações sobre jogos, consultar avaliações de outros jogadores e registrar suas próprias opiniões.

## 4. Domínio da Aplicação

O domínio do sistema envolve o gerenciamento de jogos eletrônicos, usuários e interações.

### Funcionalidades

- Cadastro e gerenciamento de usuários.
- Autenticação de usuários.
- Cadastro, consulta, edição e exclusão de jogos.
- Registro de avaliações e comentários.
- Consulta da nota média de cada jogo.
- Listagem de jogos com paginação, filtros e ordenação.
- Ranking dos jogos mais bem avaliados.
- Controle de permissões dos usuários.
- Limitação de requisições por usuário autenticado.

## 5. Objetivo do Projeto

Desenvolver uma API REST utilizando conceitos de programação back-end, com operações de CRUD, relacionamentos entre entidades e persistência de dados em banco de dados.

O projeto também aplica conceitos de modelagem de domínio, organização de código, regras de negócio, segurança e arquitetura de software.

## 6. Relacionamentos

<img width="573" height="490" alt="Diagrama de relacionamentos" src="https://github.com/user-attachments/assets/10874fe3-d72c-4b5b-8b97-8c7514ea9ebf" />

- **usuarios:** armazena os usuários cadastrados.
- **jogos:** armazena os jogos disponíveis no catálogo.
- **interacoes:** armazena as avaliações e comentários realizados pelos usuários.

## 7. Tecnologias Utilizadas

- Java 21
- Spring Boot
- Spring Web
- Spring Data JPA
- Spring Security
- Hibernate
- Bean Validation
- Banco de dados H2
- Maven
- Lombok
- Swagger / OpenAPI
- Postman
- Git e GitHub

## 8. Arquitetura da Aplicação

A aplicação foi organizada em camadas para facilitar a manutenção, a organização e a separação de responsabilidades.

- **Controller:** recebe as requisições HTTP e retorna as respostas da API.
- **Service:** concentra as regras de negócio.
- **Repository:** realiza a comunicação com o banco de dados.
- **DTO:** define os dados recebidos e retornados pela API.
- **Exception:** centraliza o tratamento de exceções.
- **Config:** reúne as configurações da aplicação, incluindo segurança e documentação.

A aplicação utiliza validação de dados, tratamento global de exceções e códigos de status HTTP adequados às operações realizadas.

## 9. Como Executar o Projeto

### Pré-requisitos

- Java 21
- Git
- IntelliJ IDEA (recomendado)
- Postman (opcional para realização dos testes)

### Clonar o repositório

```bash
git clone https://github.com/Kirbtop/Backend-Trabalho-final.git
```

### Executar pelo IntelliJ IDEA

1. Abra o projeto no IntelliJ IDEA.
2. Configure o Java 21.
3. Aguarde o carregamento das dependências do Maven.
4. Execute a classe `JogosApplication.java`.

### Executar pelo terminal

Windows:

```bash
.\mvnw.cmd spring-boot:run
```

Linux ou macOS:

```bash
./mvnw spring-boot:run
```

### Endereços disponíveis

| Recurso | Endereço |
|---|---|
| Aplicação | http://localhost:8080 |
| Swagger | http://localhost:8080/swagger-ui/index.html |
| Console H2 | http://localhost:8080/h2-console |

A página inicial disponibiliza uma interface para cadastro e teste de autenticação de usuários.

### Banco de dados

A aplicação utiliza o banco H2 com persistência em arquivo.

Configuração padrão:

- JDBC URL: `jdbc:h2:file:./data/catalogo_jogos`
- Usuário: `sa`
- Senha: em branco

### Postman

A coleção de requisições está disponível na pasta `postman` do repositório.

Para utilizá-la:

1. Abra o Postman.
2. Selecione a opção Import.
3. Importe a coleção disponibilizada no projeto.
4. Certifique-se de que a aplicação está em execução.
5. Configure a autenticação nas requisições protegidas.

## 10. Endpoints da API

### Jogos

| Método | Endpoint | Descrição |
|---|---|---|
| GET | /jogos | Listar jogos |
| GET | /jogos/{id} | Buscar jogo pelo ID |
| POST | /jogos | Cadastrar jogo |
| PUT | /jogos/{id} | Atualizar jogo |
| DELETE | /jogos/{id} | Excluir jogo |
| GET | /jogos/{id}/media | Consultar média das avaliações |
| GET | /jogos/ranking | Consultar ranking dos jogos |

### Usuários

| Método | Endpoint | Descrição |
|---|---|---|
| GET | /usuarios | Listar usuários |
| GET | /usuarios/{id} | Buscar usuário pelo ID |
| POST | /usuarios | Cadastrar usuário |
| PUT | /usuarios/{id} | Atualizar usuário |
| DELETE | /usuarios/{id} | Excluir usuário |

### Interações

| Método | Endpoint | Descrição |
|---|---|---|
| GET | /interacoes | Listar interações |
| GET | /interacoes/{id} | Buscar interação pelo ID |
| POST | /interacoes | Cadastrar interação |
| PUT | /interacoes/{id} | Atualizar interação |
| DELETE | /interacoes/{id} | Excluir interação |

Os demais detalhes das requisições, parâmetros e autenticação podem ser consultados na documentação Swagger.

## 11. Paginação, Filtros e Ordenação

As listagens de jogos, usuários e interações possuem suporte à paginação e ordenação.

### Exemplos de requisições

Listagem paginada:

```http
GET /jogos?page=0&size=2
```

Filtro por gênero:

```http
GET /jogos?genero=FPS
```

Filtro por título:

```http
GET /jogos?titulo=Valorant
```

Filtro por nota média:

```http
GET /jogos?notaMin=8&notaMax=9
```

Ordenação crescente por ID:

```http
GET /jogos?sort=id,asc
```

Ordenação decrescente por ID:

```http
GET /jogos?sort=id,desc
```

Listagem paginada de usuários:

```http
GET /usuarios?page=0&size=2&sort=id,asc
```

Filtro de interações por usuário:

```http
GET /interacoes?usuarioId=1
```

Filtro de interações por jogo:

```http
GET /interacoes?jogoId=1
```

## 12. Funcionalidades Extras

### Swagger / OpenAPI

Documentação interativa dos endpoints da API, permitindo consultar parâmetros e realizar requisições diretamente pelo navegador.

### Interface de Cadastro e Login

Interface web para cadastro de usuários e teste de autenticação.

### Ranking de Jogos

Permite consultar os jogos mais bem avaliados, considerando um limite de resultados e uma quantidade mínima de avaliações.

```http
GET /jogos/ranking?limite=3&minAvaliacoes=2
```

### Média das Avaliações

Permite consultar a nota média e a quantidade de avaliações de determinado jogo.

```http
GET /jogos/3/media
```

### Segurança e Permissões

A aplicação utiliza Spring Security para autenticação e controle de acesso.

As operações de alteração e exclusão de contas e interações possuem verificações de propriedade.

## 13. Carta-desafio — Rate Limiting

### Objetivo

Implementar um mecanismo de limitação de requisições por usuário autenticado, evitando o uso excessivo do endpoint de cadastro de interações.

### Implementação

O Rate Limiting foi desenvolvido utilizando um serviço de controle de requisições e um filtro integrado ao Spring Security.

- **RateLimitService:** controla a quantidade de requisições por usuário.
- **RateLimitFilter:** intercepta as requisições POST /interacoes.
- **SecurityConfig:** integra o filtro ao fluxo de autenticação.

### Configuração

Os parâmetros podem ser alterados no arquivo `application.properties`:

```properties
rate-limit.max-requests=3
rate-limit.window-seconds=60
```

Cada usuário autenticado pode realizar até três requisições dentro de uma janela de 60 segundos.

Ao ultrapassar o limite, a API retorna HTTP 429 (Too Many Requests), acompanhado do cabeçalho Retry-After, que informa o tempo restante de espera em segundos.

### Resultados dos Testes

| Cenário | Resultado |
|---|---|
| Primeiras três requisições válidas | 201 Created |
| Quarta requisição dentro do intervalo | 429 Too Many Requests |
| Cabeçalho Retry-After | Presente |
| Nova requisição após o intervalo | 201 Created |
| Requisição de outro usuário não bloqueado | 201 Created |
| GET /jogos sem autenticação | 200 OK |
| GET /jogos/1 sem autenticação | 200 OK |

### Evidências

Os registros dos testes realizados no Postman estão organizados na pasta `evidencias/rate-limiting`.

### Considerações Técnicas

O controle é realizado individualmente pelo e-mail do usuário autenticado e armazenado em memória.

As requisições GET não são afetadas pela limitação.

Por utilizar armazenamento em memória, os contadores são reiniciados quando a aplicação é reiniciada. A solução foi desenvolvida para execução em uma única instância da API.

## 14. Testes Realizados

Foram realizados testes manuais utilizando Postman, Swagger e navegador, contemplando:

- Operações de CRUD.
- Cadastro e autenticação de usuários.
- Paginação das listagens.
- Filtros de jogos.
- Ordenação crescente e decrescente.
- Ranking dos jogos.
- Média das avaliações.
- Rate Limiting por usuário autenticado.
- Retorno HTTP 429 e cabeçalho Retry-After.
- Execução da aplicação após a integração das funcionalidades na branch main.

## 15. Conclusão

O projeto aplica os principais conceitos de desenvolvimento back-end abordados na disciplina, incluindo construção de APIs REST, persistência de dados, arquitetura em camadas, validação, segurança e tratamento de exceções.

Além dos requisitos principais, foram implementadas funcionalidades complementares que ampliam os recursos da aplicação e facilitam sua utilização.
