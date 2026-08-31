# Realize API

API REST simplificada para um banco digital: cadastro/consulta de contas, transferência de valores entre contas, consulta de movimentações financeiras e notificação ao cliente após uma transferência concluída.

## Stack Tecnológica

- **Linguagem**: Java 21
- **Framework**: Spring Boot 4.1.1
- **Banco de Dados**: PostgreSQL (via Docker)
- **Build**: Maven
- **Documentação**: SpringDoc OpenAPI (Swagger UI)
- **Outros**: Lombok, Bean Validation

## Como rodar o projeto

### Pré-requisitos

- Java 21
- Docker e Docker Compose (para o PostgreSQL)

### 1. Subir o banco de dados (PostgreSQL via Docker)

```bash
docker compose up -d
```

Isso inicia um container PostgreSQL exposto em `localhost:5432`, com o banco `realize_api`, usuário `realize` e senha `realize` (todos configuráveis via variáveis de ambiente `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`).

### 2. Executar a aplicação

```bash
./mvnw spring-boot:run
```

A API sobe em **http://localhost:8080**.

Ao subir, o sistema **pré-carrega 3 contas** para testes: Stephen Curry (R$ 1.000), Tom Brady (R$ 500,50), Michael Jordan (R$ 2.500).

### 3. Executar os testes

```bash
./mvnw test
```

> O teste de contexto completo (`RealizeApiApplicationTests`) usa **Testcontainers** para subir automaticamente um container PostgreSQL descartável durante a execução (via `@ServiceConnection`), portanto **não é necessário** ter o `docker compose up -d` do passo 1 em execução para rodá-lo — basta ter o Docker instalado e em execução na máquina. Os demais testes (unitários de `service` e de `controller`, via `@WebMvcTest` com dependências mockadas) não dependem de banco de dados nem de Docker.

### 4. Build (pacote JAR)

```bash
./mvnw clean package
```

## Swagger (OpenAPI)

Com a aplicação em execução, a documentação interativa está disponível em:

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

## Endpoints principais

Toda a API usa **UUID** nos recursos (nunca ID numérico), para evitar enumeração e aumentar a segurança.

| Método | Recurso | Descrição |
|---|---|---|
| GET | `/api/contas` | Listar contas (retorna `uuid`, `nome`, `saldo`) |
| GET | `/api/contas/{uuid}` | Buscar conta por UUID |
| GET | `/api/contas/{uuid}/movimentacoes` | Movimentações da conta |
| POST | `/api/contas` | Cadastrar conta (`nome`, `saldoInicial`); resposta com `uuid` |
| POST | `/api/transferencias` | Transferência: body com `contaOrigemUuid`, `contaDestinoUuid`, `valor` |
| GET | `/api/transferencias/conta/{contaUuid}` | Transferências da conta |
| GET | `/api/notificacoes/conta/{contaUuid}` | Notificações da conta |

## Estrutura do projeto

```
src/main/java/com/realize/realize_api/
├── config/         # DataLoader (dados iniciais), OpenApiConfig (Swagger)
├── constant/        # ApiPaths, TableNames, ColumnNames
├── controller/      # REST (Conta, Transferencia, Notificacao)
├── domain/          # Entidades JPA (Conta, Transferencia, Notificacao)
├── dto/             # Request/Response (records)
├── event/           # TransferCompletedEvent (evento de domínio)
├── exception/       # BusinessException, ResourceNotFoundException, GlobalExceptionHandler
├── repository/      # JpaRepository + JpaSpecificationExecutor
├── service/         # Regras de negócio
└── specification/   # JPA Specifications (consultas dinâmicas)
```

## Decisões de design e arquitetura

### Arquitetura em camadas

O projeto segue uma arquitetura em camadas clássica (`controller` → `service` → `repository`/`domain`), com DTOs desacoplando a API HTTP do modelo de persistência. Objetivo: responsabilidades claras, testes por camada e evolução sem acoplar HTTP ao domínio.

### Banco de dados: PostgreSQL via Docker

O `docker-compose.yml` sobe um container PostgreSQL isolado, com dados persistidos em um volume nomeado. As credenciais e a conexão (`application.yaml`) são parametrizáveis por variáveis de ambiente (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`), permitindo o mesmo artefato em diferentes ambientes sem alterar código.

### Testes de contexto com Testcontainers

O `RealizeApiApplicationTests` (`@SpringBootTest`) usa o módulo **Testcontainers** (`spring-boot-testcontainers` + `org.testcontainers:postgresql`) com `@ServiceConnection` para provisionar automaticamente um container PostgreSQL efêmero durante a execução do teste. Isso evita que o build (`mvn clean install`) dependa de um Postgres previamente iniciado manualmente (`docker compose up -d`), exigindo apenas que o Docker esteja instalado e em execução na máquina — tornando o pipeline de CI/CD e a experiência local mais confiáveis e reprodutíveis.

### Consistência e alta concorrência

A transferência de fundos é a operação crítica do sistema, sujeita a condições de corrida em cenários de alta concorrência (duas transferências simultâneas na mesma conta). Para garantir consistência:

- `@Transactional` delimita a unidade de trabalho da transferência (débito + crédito + registro da transferência), garantindo atomicidade (rollback em caso de falha).
- **Lock pessimista** (`@Lock(PESSIMISTIC_WRITE)` em `findByIdForUpdate`) é aplicado às contas de origem e destino antes de qualquer leitura/alteração de saldo, serializando o acesso concorrente às mesmas contas no nível do banco.
- **Lock otimista complementar** (`@Version` na entidade `Conta`) adiciona uma segunda camada de proteção contra atualizações perdidas.

### Notificação assíncrona ao commit (`@TransactionalEventListener`)

Após uma transferência ser persistida, o `TransferenciaService` publica um evento de domínio (`TransferCompletedEvent`) através do `ApplicationEventPublisher`, em vez de chamar o serviço de notificação diretamente. O `NotificacaoService` escuta esse evento com:

```java
@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
public void onTransferCompleted(TransferCompletedEvent event) { ... }
```

Essa abordagem garante que a notificação só é disparada **depois que a transação da transferência é efetivamente confirmada no banco**, evitando notificar o cliente sobre uma transferência que sofreu rollback (ex.: falha de saldo insuficiente detectada tardiamente, erro de infraestrutura). Também desacopla a lógica de notificação da lógica de transferência, facilitando a evolução para notificações assíncronas reais (e-mail, push, fila) sem alterar `TransferenciaService`.

### Identificadores UUID

Os recursos expostos pela API usam UUID como identificador público (gerado via `@PrePersist`), em vez do ID numérico interno (auto incremento), evitando enumeração de recursos e vazamento de informação sobre volume de dados.

### Consultas com JPA Specifications

Consultas de transferências e notificações por conta usam `JpaSpecificationExecutor` com `Specification`s dedicadas (`TransferenciaSpecification`, `NotificacaoSpecification`, `ContaSpecification`), permitindo compor filtros dinâmicos sem duplicar métodos de repositório.

### Tratamento de erros

Um `GlobalExceptionHandler` centraliza a tradução de exceções de negócio (`BusinessException` → 422, `ResourceNotFoundException` → 404) em respostas HTTP consistentes.

### Testes

Testes unitários de `service` (com Mockito, isolando repositórios e o `ApplicationEventPublisher`) cobrem as regras de negócio de transferência e notificação, incluindo casos de erro (saldo insuficiente, conta inexistente, contas iguais). Testes de `controller` usam `@WebMvcTest` com `@MockitoBean` para validar contratos HTTP (status codes, payloads) sem subir o contexto completo da aplicação nem depender do banco de dados.
