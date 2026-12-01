# Juno Core CRM

API REST para gerenciar empresas e contatos associados a elas. O serviço oferece operações de cadastro, consulta, atualização e desativação, com persistência em MySQL.

> **Status:** em desenvolvimento (`0.0.1-SNAPSHOT`)

## Sumário

- [Visão geral](#visão-geral)
- [Tecnologias](#tecnologias)
- [Pré-requisitos](#pré-requisitos)
- [Configuração](#configuração)
- [Executar a aplicação](#executar-a-aplicação)
- [Rotas da API](#rotas-da-api)
  - [Health check](#health-check)
  - [Empresas](#empresas)
  - [Contatos](#contatos)
- [Validação e erros](#validação-e-erros)
- [Documentação OpenAPI](#documentação-openapi)
- [Testes](#testes)
- [Organização do código](#organização-do-código)

## Visão geral

O CRM mantém dois recursos principais:

- **Empresa:** nome do cliente, nome da empresa, e-mail, telefone, estado ativo e data de criação.
- **Contato:** nome, cargo, e-mail, telefone, estado ativo e vínculo com uma empresa.

Empresas e contatos são desativados logicamente: a API altera o estado ativo, sem oferecer uma rota de exclusão física.

## Tecnologias

| Componente | Uso |
| --- | --- |
| Java 21 | Linguagem e runtime |
| Spring Boot 3.5.15 | Inicialização e configuração da aplicação |
| Spring Web | Endpoints REST |
| Spring Data JPA / Hibernate | Persistência relacional |
| Jakarta Bean Validation | Validação dos campos de entrada |
| MySQL Connector/J | Conexão com MySQL |
| Springdoc OpenAPI | Especificação OpenAPI e Swagger UI |
| Maven Wrapper | Build e execução sem instalação global do Maven |

## Pré-requisitos

- JDK 21 instalado e disponível no `PATH`.
- MySQL em execução e acessível pela aplicação.
- O Maven Wrapper incluído no repositório (`mvnw.cmd` no Windows ou `mvnw` em Linux/macOS).

## Configuração

### Banco de dados

A configuração padrão aponta para `localhost:3306/crmdatabase`. Crie esse banco antes de iniciar a aplicação:

```sql
CREATE DATABASE crmdatabase;
```

A aplicação lê as propriedades de `src/main/resources/application.properties`. Informe credenciais válidas para o seu MySQL. Para não gravar credenciais no arquivo, você pode defini-las no ambiente. No PowerShell:

```powershell
$env:SPRING_DATASOURCE_URL = "jdbc:mysql://localhost:3306/crmdatabase"
$env:SPRING_DATASOURCE_USERNAME = "seu_usuario"
$env:SPRING_DATASOURCE_PASSWORD = "sua_senha"
```

No Bash:

```bash
export SPRING_DATASOURCE_URL="jdbc:mysql://localhost:3306/crmdatabase"
export SPRING_DATASOURCE_USERNAME="seu_usuario"
export SPRING_DATASOURCE_PASSWORD="sua_senha"
```

O Hibernate está configurado com `spring.jpa.hibernate.ddl-auto=update`: ele atualiza o esquema ao iniciar. `spring.jpa.show-sql=true` também imprime SQL nos logs. Para produção, revise essas opções e use uma estratégia controlada de migração de banco.

> Há também um arquivo `application-example.properties`, que usa o nome de banco `juno_core_crm`. A configuração efetivamente carregada por padrão é `application.properties` (`crmdatabase`).

## Executar a aplicação

Execute a partir da raiz do repositório.

**Windows (PowerShell):**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux ou macOS:**

```bash
./mvnw spring-boot:run
```

Por padrão, a aplicação fica disponível em `http://localhost:8080`.

## Rotas da API

Os exemplos usam `http://localhost:8080` como endereço base. Os corpos de criação e atualização usam JSON; os campos indicados são obrigatórios e não podem estar vazios.

### Health check

| Método | Rota | Resultado |
| --- | --- | --- |
| `GET` | `/health` | Estado da aplicação |

```json
{"status":"UP"}
```

### Empresas

| Método | Rota | Descrição |
| --- | --- | --- |
| `POST` | `/companies` | Cria uma empresa |
| `GET` | `/companies` | Lista todas as empresas |
| `GET` | `/companies/{id}` | Busca uma empresa pelo ID |
| `PUT` | `/companies/{id}` | Substitui os dados editáveis da empresa |
| `PATCH` | `/companies/{id}/deactivate` | Desativa a empresa |
| `GET` | `/companies/active` | Lista empresas ativas |
| `GET` | `/companies/search?name={texto}` | Busca pelo nome do cliente |
| `GET` | `/companies/search?companyName={texto}` | Busca pelo nome da empresa |

As buscas são parciais e ignoram diferenças entre maiúsculas e minúsculas. Se `/companies/search` for chamado sem `name` ou `companyName`, o código atual retorna todas as empresas.

**Criar empresa** — `POST /companies`:

```json
{
  "clientName": "Ana Silva",
  "companyName": "Acme Ltda.",
  "email": "ana@acme.example",
  "phone": "+55 11 99999-0000"
}
```

Exemplo de resposta:

```json
{
  "idCompany": 1,
  "clientName": "Ana Silva",
  "companyName": "Acme Ltda.",
  "email": "ana@acme.example",
  "phone": "+55 11 99999-0000",
  "activeCompany": true,
  "createdAt": "2026-11-29"
}
```

**Exemplo com cURL:**

```bash
curl -X POST http://localhost:8080/companies \
  -H "Content-Type: application/json" \
  -d '{"clientName":"Ana Silva","companyName":"Acme Ltda.","email":"ana@acme.example","phone":"+55 11 99999-0000"}'
```

### Contatos

| Método | Rota | Descrição |
| --- | --- | --- |
| `POST` | `/contacts/company/{companyId}` | Cria um contato associado à empresa indicada |
| `GET` | `/contacts` | Lista todos os contatos |
| `GET` | `/contacts/active` | Lista os contatos ativos |
| `GET` | `/contacts/company/{companyId}` | Lista os contatos da empresa |
| `GET` | `/contacts/{contactId}` | Busca um contato pelo ID |
| `PUT` | `/contacts/{contactId}` | Atualiza os dados editáveis do contato |
| `PATCH` | `/contacts/{contactId}/deactivate` | Desativa o contato |

**Criar contato** — `POST /contacts/company/1`:

```json
{
  "name": "Carlos Souza",
  "role": "Compras",
  "email": "carlos@acme.example",
  "phone": "+55 11 98888-0000"
}
```

Exemplo de resposta:

```json
{
  "idContact": 1,
  "name": "Carlos Souza",
  "role": "Compras",
  "email": "carlos@acme.example",
  "phone": "+55 11 98888-0000",
  "active": true,
  "idCompany": 1
}
```

Se a empresa existir sem contatos, a consulta retorna `200 OK` com `[]`. Se a empresa não existir, retorna `404 Not Found`.

## Validação e erros

Os campos de texto dos pedidos de empresa (`clientName`, `companyName`, `email`, `phone`) e de contato (`name`, `role`, `email`, `phone`) usam `@NotBlank`. O campo `email` também usa `@Email` para validar o formato na criação e na atualização.

O tratamento global retorna erros no formato:

```json
{
  "status": 404,
  "message": "Company not found",
  "timestamp": "2026-11-29T12:00:00"
}
```

| HTTP | Situação | Mensagem típica |
| --- | --- | --- |
| `400 Bad Request` | Campo obrigatório ausente ou vazio, ou e-mail inválido | `Validation error` |
| `400 Bad Request` | Corpo JSON ausente ou inválido | `Invalid request body` |
| `400 Bad Request` | ID de rota não numérico | `Invalid request parameter` |
| `404 Not Found` | Empresa ou contato não encontrado | `Company not found` / `Contact not found` |
| `500 Internal Server Error` | Erro não tratado | `Internal server error` |

## Documentação OpenAPI

Com a aplicação em execução:

- Swagger UI: [`http://localhost:8080/swagger-ui.html`](http://localhost:8080/swagger-ui.html)
- Especificação OpenAPI: [`http://localhost:8080/v3/api-docs`](http://localhost:8080/v3/api-docs)

## Testes

O teste de inicialização usa H2 em memória. A suíte roda sem um servidor MySQL local.

Execute os testes automatizados com:

```powershell
.\mvnw.cmd test
```

Ou em Linux/macOS:

```bash
./mvnw test
```

## Organização do código

```text
src/main/java/com/juno/corecrm/
├── controller/   # Endpoints REST
├── domain/entity/ # Entidades JPA Company e Contact
├── dto/           # Modelos de entrada e saída da API
├── exception/     # Exceções e tratamento global de erros
├── repository/    # Repositórios Spring Data JPA
└── service/       # Regras de aplicação e conversão para DTOs
```

O ponto de entrada da aplicação é `JunoCoreCrmApplication`. Os arquivos de configuração estão em `src/main/resources`.
