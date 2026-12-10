# Payment API

API REST desenvolvida em Java com Spring Boot para gerenciamento de pagamentos com cartão de crédito. O projeto permite criar pagamentos, consultar transações e realizar o estorno de pagamentos autorizados.

A aplicação utiliza PostgreSQL para persistência dos dados e aplica o padrão de projeto **Strategy** para organizar e encapsular as regras de validação de cada modalidade de pagamento.

## Tecnologias utilizadas

- Java
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Flyway
- Bean Validation
- Lombok
- Maven
- JUnit 5 e Mockito
- OpenAPI / Swagger
- Docker e Docker Compose

## Funcionalidades

- Criação de pagamentos com cartão de crédito.
- Validação das regras de negócio de acordo com a modalidade de pagamento.
- Geração de NSU e código de autorização.
- Consulta de todos os pagamentos.
- Consulta de pagamentos com filtro por status.
- Consulta de pagamento por identificador.
- Estorno de pagamentos autorizados.
- Persistência das transações em banco de dados PostgreSQL.

## Endpoints

A API utiliza o prefixo `/v1/payments`.

| Método | Endpoint | Descrição |
|---|---|---|
| `POST` | `/v1/payments` | Cria um novo pagamento. |
| `GET` | `/v1/payments` | Retorna todos os pagamentos cadastrados. |
| `GET` | `/v1/payments?status=AUTORIZADO` | Retorna os pagamentos filtrados por status. |
| `GET` | `/v1/payments/{id}` | Consulta um pagamento pelo identificador. |
| `PATCH` | `/v1/payments/{id}/reversal` | Realiza o estorno de um pagamento autorizado. |

### Criar pagamento

**POST** `/v1/payments`

Cria uma nova transação a partir dos dados enviados na requisição.

Durante o processamento, a aplicação:
1. Verifica se já existe uma transação com o identificador informado.
2. Valida os dados de acordo com a modalidade de pagamento selecionada.
3. Gera o NSU e o código de autorização.
4. Define o status inicial da transação como `AUTORIZADO`.
5. Persiste a transação no banco de dados.
6. Retorna os dados do pagamento criado.

**Status de resposta:**
- `201 Created`: pagamento criado com sucesso.
- `400 Bad Request`: dados inválidos ou regras de negócio não atendidas.
- `409 Conflict`: já existe um pagamento com o identificador informado.

### Consultar pagamentos

**GET** `/v1/payments`

Retorna a lista de pagamentos cadastrados.

É possível filtrar os resultados pelo status da transação utilizando o parâmetro opcional `status`.

Exemplo:

`GET /v1/payments?status=AUTORIZADO`

**Status de resposta:**
- `200 OK`: consulta realizada com sucesso.

### Consultar pagamento por ID

**GET** `/v1/payments/{id}`

Retorna os dados de uma transação específica, utilizando seu identificador como parâmetro da URL.

**Status de resposta:**
- `200 OK`: pagamento encontrado.
- `404 Not Found`: pagamento não encontrado.

### Estornar pagamento

**PATCH** `/v1/payments/{id}/reversal`

Realiza o estorno de uma transação previamente autorizada.

A operação verifica se o pagamento existe e se está com status `AUTORIZADO`. Após a validação, seu status é atualizado para `CANCELADO`.

Pagamentos já cancelados ou com status diferente de autorizado não podem ser estornados.

**Status de resposta:**
- `200 OK`: estorno realizado com sucesso.
- `400 Bad Request`: operação de estorno não permitida.
- `404 Not Found`: pagamento não encontrado.

## Padrão de projeto Strategy

O padrão **Strategy** foi aplicado na validação das modalidades de pagamento.

Como cada modalidade possui regras de negócio específicas, a implementação utiliza estratégias independentes para encapsular essas validações, evitando a concentração de condicionais em um único serviço.

Foram implementadas três estratégias:

| Estratégia | Modalidade | Responsabilidade |
|---|---|---|
| `OneTimePaymentStrategy` | À vista (`AVISTA`) | Valida as regras específicas para pagamentos em uma única parcela. |
| `MerchantInstallmentPaymentStrategy` | Parcelado pela loja (`PARCELADO LOJA`) | Valida as regras específicas para pagamentos parcelados pela loja. |
| `IssuerInstallmentPaymentStrategy` | Parcelado pelo emissor (`PARCELADO EMISSOR`) | Valida as regras específicas para pagamentos parcelados pelo emissor. |

As estratégias implementam a interface `PaymentValidationStrategy`, que define um contrato comum para as validações.

O `PaymentService` recebe as estratégias por injeção de dependência e as organiza em um mapa, utilizando o tipo de pagamento como chave. Dessa forma, durante a criação de uma transação, a estratégia correspondente é identificada e executada dinamicamente.

Essa abordagem facilita a manutenção e a evolução das regras de negócio, permitindo adicionar novas modalidades de pagamento sem modificar a estrutura principal do serviço.

## Executando o projeto

### Pré-requisitos

Para executar o projeto localmente, é necessário ter instalado:

- Java compatível com a versão utilizada no projeto.
- Maven.
- PostgreSQL.

### Execução local

1. Configure as credenciais e a URL de conexão com o PostgreSQL no arquivo `application.yml` ou nas variáveis de ambiente utilizadas pela aplicação.
2. Execute as migrations do Flyway para preparar o banco de dados.
3. Execute a aplicação utilizando o Maven:

```bash
./mvnw spring-boot:run
```

No Windows:

```bash
mvnw.cmd spring-boot:run
```

A aplicação ficará disponível em:

`http://localhost:8080`

### Execução com Docker Compose

O projeto também pode ser executado utilizando Docker Compose, que inicializa automaticamente o banco de dados PostgreSQL e o container da aplicação.

Na raiz do projeto, execute:

```bash
docker compose up --build
```

Esse comando realiza o build da imagem da aplicação e inicia os containers necessários para sua execução.

Após a inicialização, a API estará disponível em:

`http://localhost:8080`

Para encerrar os containers:

```bash
docker compose down
```

## Documentação da API

A documentação interativa dos endpoints está disponível por meio do Swagger UI:

`http://localhost:8080/api/swagger-ui/index.html`

A especificação OpenAPI pode ser acessada em:

`http://localhost:8080/v3/api-docs`
