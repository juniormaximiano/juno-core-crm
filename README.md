# Juno Core CRM

API REST e interface web para gerenciar empresas e contatos associados a elas. O serviço oferece operações de cadastro, consulta, atualização e desativação, com persistência em MySQL.

> **Versão:** 1.0.0

## Sumário

- [Visão geral](#visão-geral)
- [Tecnologias](#tecnologias)
- [Pré-requisitos](#pré-requisitos)
- [Configuração](#configuração)
- [Executar com Docker Compose](#executar-com-docker-compose)
- [Executar a aplicação sem Docker](#executar-a-aplicação-sem-docker)
- [Rotas da API](#rotas-da-api)
  - [Health check](#health-check)
  - [Empresas](#empresas)
  - [Contatos](#contatos)
- [Validação e erros](#validação-e-erros)
- [Front-end](#front-end)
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
| React + TypeScript + Vite | Interface web para empresas e contatos |
| Docker Compose | Inicialização local da API, do MySQL e da interface |

## Pré-requisitos

- JDK 21 instalado e disponível no `PATH`.
- Docker com Docker Compose, para executar a stack completa.
- MySQL em execução, se for executar a API sem Docker.
- Node.js 22.12+ e npm, apenas para executar o front-end fora do Docker.
- O Maven Wrapper incluído no repositório (`mvnw.cmd` no Windows ou `mvnw` em Linux/macOS).

## Configuração

### Banco de dados

A aplicação exige URL, usuário e senha do banco por variáveis de ambiente. Não há credenciais padrão no arquivo versionado. Para MySQL local:

```sql
CREATE DATABASE juno_core_crm;
```

A aplicação lê as propriedades de `src/main/resources/application.properties`. No PowerShell:

```powershell
$env:SPRING_DATASOURCE_URL = "jdbc:mysql://localhost:3306/juno_core_crm"
$env:SPRING_DATASOURCE_USERNAME = "seu_usuario"
$env:SPRING_DATASOURCE_PASSWORD = "sua_senha"
```

No Bash:

```bash
export SPRING_DATASOURCE_URL="jdbc:mysql://localhost:3306/juno_core_crm"
export SPRING_DATASOURCE_USERNAME="seu_usuario"
export SPRING_DATASOURCE_PASSWORD="sua_senha"
```

O Hibernate está configurado com `spring.jpa.hibernate.ddl-auto=update` para facilitar a primeira execução. Para ambientes de produção, adote migrações versionadas e altere essa opção para `validate` antes de operar dados reais.

## Executar com Docker Compose

Copie o arquivo de exemplo para `.env` e substitua os valores de exemplo por senhas locais. O arquivo `.env` é ignorado pelo Git; não coloque nele credenciais usadas em outros ambientes.

```powershell
Copy-Item .env.example .env
# Edite .env e substitua os valores MYSQL_PASSWORD e MYSQL_ROOT_PASSWORD.
docker compose up --build -d
```

No Bash:

```bash
cp .env.example .env
# Edite .env e substitua os valores MYSQL_PASSWORD e MYSQL_ROOT_PASSWORD.
docker compose up --build -d
```

Depois da inicialização:

- Interface web: `http://localhost:3000`
- API: `http://localhost:8080`
- MySQL no host: `localhost:3307`

As senhas de `.env` são marcadores para desenvolvimento local. Troque-as antes de iniciar e não reutilize senhas reais. A configuração atual não inclui autenticação de usuários e não deve ser exposta diretamente à internet.

Para parar os serviços sem apagar os dados do MySQL, execute `docker compose down` na raiz do projeto. Os dados ficam no volume Docker `mysql_data`.

## Executar a aplicação sem Docker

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
| `GET` | `/companies?page=0&size=20` | Lista empresas paginadas |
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
  "clientName": "Pessoa Exemplo",
  "companyName": "Empresa Exemplo Ltda.",
  "email": "contato@example.com",
  "phone": "+55 11 00000-0000"
}
```

Exemplo de resposta:

```json
{
  "idCompany": 1,
  "clientName": "Pessoa Exemplo",
  "companyName": "Empresa Exemplo Ltda.",
  "email": "contato@example.com",
  "phone": "+55 11 00000-0000",
  "activeCompany": true,
  "createdAt": "2026-11-29"
}
```

**Exemplo com cURL:**

```bash
curl -X POST http://localhost:8080/companies \
  -H "Content-Type: application/json" \
  -d '{"clientName":"Pessoa Exemplo","companyName":"Empresa Exemplo Ltda.","email":"contato@example.com","phone":"+55 11 00000-0000"}'
```

### Contatos

| Método | Rota | Descrição |
| --- | --- | --- |
| `POST` | `/contacts/company/{companyId}` | Cria um contato associado à empresa indicada |
| `GET` | `/contacts?page=0&size=20` | Lista contatos paginados |
| `GET` | `/contacts/active` | Lista os contatos ativos |
| `GET` | `/contacts/company/{companyId}` | Lista os contatos da empresa |
| `GET` | `/contacts/{contactId}` | Busca um contato pelo ID |
| `PUT` | `/contacts/{contactId}` | Atualiza os dados editáveis do contato |
| `PATCH` | `/contacts/{contactId}/deactivate` | Desativa o contato |

**Criar contato** — `POST /contacts/company/1`:

```json
{
  "name": "Contato Exemplo",
  "role": "Compras",
  "email": "compras@example.com",
  "phone": "+55 11 00000-0001"
}
```

Exemplo de resposta:

```json
{
  "idContact": 1,
  "name": "Contato Exemplo",
  "role": "Compras",
  "email": "compras@example.com",
  "phone": "+55 11 00000-0001",
  "active": true,
  "idCompany": 1
}
```

Se a empresa existir sem contatos, a consulta retorna `200 OK` com `[]`. Se a empresa não existir, retorna `404 Not Found`.

As rotas principais de listagem aceitam `page` (começa em `0`), `size` (20 por padrão, máximo 100) e `sort`. Por exemplo: `/companies?page=0&size=10&sort=companyName,asc`. A resposta contém `content`, `number`, `totalPages` e `totalElements`, além dos metadados de paginação do Spring.

As rotas `/companies/active`, `/companies/search`, `/contacts/active` e `/contacts/company/{companyId}` continuam retornando listas sem paginação.

## Validação e erros

Os campos de texto dos pedidos de empresa (`clientName`, `companyName`, `email`, `phone`) e de contato (`name`, `role`, `email`, `phone`) usam `@NotBlank`. O campo `email` também usa `@Email` para validar o formato na criação e na atualização.

O tratamento global retorna erros no formato:

```json
{
  "status": 404,
  "message": "Company not found",
  "timestamp": "2026-11-29T12:00:00",
  "errors": []
}
```

Erros de validação incluem `field` e `message` em cada item de `errors`. Exemplo: `{"status":400,"message":"Validation error","errors":[{"field":"email","message":"must be a well-formed email address"}]}`.

| HTTP | Situação | Mensagem típica |
| --- | --- | --- |
| `400 Bad Request` | Campo obrigatório ausente ou vazio, ou e-mail inválido | `Validation error` |
| `400 Bad Request` | Corpo JSON ausente ou inválido | `Invalid request body` |
| `400 Bad Request` | ID de rota não numérico | `Invalid request parameter` |
| `404 Not Found` | Empresa ou contato não encontrado | `Company not found` / `Contact not found` |
| `409 Conflict` | E-mail já cadastrado ou conflito com uma restrição dos dados | `Email already exists` / `Request conflicts with existing data` |
| `500 Internal Server Error` | Erro não tratado | `Internal server error` |

Exceções inesperadas são registradas no log do servidor com stack trace; a resposta HTTP não inclui detalhes internos. E-mails são normalizados para minúsculas e únicos dentro de cada tipo de recurso. A constraint de unicidade exige que a base existente não tenha duplicatas antes da atualização do esquema.

## Front-end

O front-end React/TypeScript lista, cadastra e desativa empresas e contatos. Para desenvolvimento separado, suba primeiro a API em `localhost:8080` e execute:

```bash
cd frontend
npm install
npm run dev
```

O Vite encaminha chamadas `/api` para a API local. No Docker Compose, o Nginx faz esse encaminhamento sem abrir CORS para qualquer origem.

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
