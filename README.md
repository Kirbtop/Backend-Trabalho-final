# Plataforma de Avaliação e Catálogo de Jogos

## 1. Tema do Projeto
Desenvolvimento de uma plataforma web para catálogo e avaliação de jogos eletrônicos, permitindo que usuários consultem jogos, visualizem informações, registrem avaliações e compartilhem suas opiniões com outros jogadores.

## 2. Integrantes
   
- Integrante 1 – Gabriela Gorrese

- Integrante 2 – Kaio Souza Cadorin

- Integrante 3 – Paulocesar Galdino

- Integrante 4 – Vinícius Nunes

## 3. Problema

Atualmente, muitos jogadores procuram informações sobre jogos em diferentes sites e plataformas, dificultando a comparação de títulos, a consulta de avaliações e a organização de seus jogos favoritos.

O projeto busca resolver esse problema por meio de uma plataforma centralizada, na qual os usuários possam encontrar informações sobre jogos, consultar avaliações de outros jogadores e registrar suas próprias opiniões.

Dessa forma, a aplicação pretende facilitar a escolha de novos jogos e proporcionar um espaço para interação entre pessoas que compartilham o mesmo interesse.

## 4. Domínio da Aplicação

O domínio do sistema envolve o gerenciamento de jogos eletrônicos, usuários e avaliações.

A plataforma contará inicialmente com as seguintes funcionalidades:

Cadastro e gerenciamento de usuários.
Cadastro, consulta, edição e exclusão de jogos.
Exibição de informações dos jogos, como título, descrição, gênero, desenvolvedora e data de lançamento.
Registro de avaliações e comentários pelos usuários.
Consulta da nota média de cada jogo.
Listagem e pesquisa de jogos no catálogo.
Principais entidades

## 5. Objetivo do Projeto

Desenvolver uma API REST utilizando conceitos de programação back-end, com operações de CRUD, relacionamentos entre entidades e persistência de dados em banco de dados.

O projeto também busca aplicar conceitos de modelagem de domínio, organização de código, regras de negócio e arquitetura de software.

## 6. Relacionamentos

<img width="573" height="490" alt="image" src="https://github.com/user-attachments/assets/10874fe3-d72c-4b5b-8b97-8c7514ea9ebf" />

- usuarios: armazena os usuários cadastrados.

- jogos: armazena os jogos disponíveis no catálogo.

- interacoes: armazena as avaliações feitas pelos usuários.

## 7. Tecnologias (proposta inicial)

Linguagem: Java
Framework: Spring Boot
Banco de dados: H2
Arquitetura: API REST

As tecnologias poderão ser ajustadas conforme os requisitos da disciplina.

## 8. Como iniciar o projeto

Aplicativos necessários: Postman e InteliJ IDEA

- Clone o projeto e abra ele no IntelliJ com o Java 21 e executar a classe JogosApplication.java

- Abra o Postman, clique na seta no canto superior esquerdo, vá em files -> import e importe o arquivo .JSON que está na pasta "Postman" do projeto

- Após abrir o projeto no IntelliJ, abra "http://localhost:8080" no seu navegador para acessar a API

- Para abrir o Swagger, basta acessar este link "http://localhost:8080/swagger-ui/index.html#/"

O conteúdo presente no "http://localhost:8080" é um cadastro de usuário e teste de login, foi feito no inicio para adicionar usuário, não há necessidade dele no momento mas foi mantido no projeto.


## Carta-desafio — Rate Limiting

### Objetivo

Implementar um mecanismo de limitação de requisições por usuário autenticado, evitando o uso excessivo do endpoint de cadastro de interações.

### Implementação

O Rate Limiting foi desenvolvido utilizando um serviço de controle de requisições e um filtro integrado ao Spring Security.

- RateLimitService: controla a quantidade de requisições por usuário.
- RateLimitFilter: intercepta as requisições POST /interacoes.
- SecurityConfig: integra o filtro ao fluxo de autenticação.

### Configuração

Os parâmetros podem ser alterados no arquivo application.properties:

```properties
rate-limit.max-requests=3
rate-limit.window-seconds=60
```

Cada usuário autenticado pode realizar até três requisições dentro de uma janela de 60 segundos.

Ao ultrapassar o limite, a API retorna HTTP 429 (Too Many Requests), acompanhado do cabeçalho Retry-After, que informa o tempo restante de espera em segundos.

### Resultados dos testes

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

### Considerações técnicas

O controle é realizado individualmente pelo e-mail do usuário autenticado e armazenado em memória. As requisições GET não são afetadas pela limitação.

Por utilizar armazenamento em memória, os contadores são reiniciados quando a aplicação é reiniciada. A solução foi desenvolvida para execução em uma única instância da API.

:)
