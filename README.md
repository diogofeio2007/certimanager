# CertiManager — Gestão de Certificados

Backend de uma aplicação para gerir certificados profissionais (AWS, Azure, Scrum, entre outros), acompanhar datas de validade e preservar o histórico de renovações em equipas de TI.

> **Estado do projeto:** Em desenvolvimento.

## Objetivo

Ajudar funcionários a acompanhar as suas certificações e chefes de equipa a identificar certificados prestes a expirar. O projeto tem também um objetivo de aprendizagem: aprofundar Java, Spring Boot, Clean Architecture, persistência, segurança e testes automatizados.

## Funcionalidades

### Implementadas

- Modelos de domínio de utilizadores e equipas, com identificadores UUID.
- Persistência em PostgreSQL, com entidades JPA separadas do domínio.
- Criação inicial de uma equipa e do respetivo chefe, com configurações externas e transação conjunta.
- Proteção das palavras-passe com BCrypt.
- Registo autónomo de funcionários, sem obrigatoriedade de pertencer a uma equipa.
- Adesão posterior a uma equipa através de um código de seis algarismos.
- Testes unitários dos casos de uso de registo e adesão.

As operações de registo e adesão já existem como casos de uso Java; ainda não estão expostas como endpoints HTTP nesta fase.

### Planeadas

- Autenticação com JWT e proteção dos endpoints com Spring Security.
- Consulta do perfil do utilizador autenticado.
- Catálogo de tipos de certificado.
- Registo, consulta, atualização e remoção de certificados.
- Cálculo do estado dos certificados e consulta dos que estão a expirar.
- Histórico de renovações e autorização por perfil e equipa.
- Frontend em React e TypeScript, depois do backend.

## Tecnologias

| Área | Tecnologia |
| --- | --- |
| Linguagem | Java 21 |
| Framework | Spring Boot 4 |
| Build | Maven (Maven Wrapper) |
| Web e validação | Spring Web MVC, Jakarta Bean Validation |
| Persistência | Spring Data JPA, Hibernate |
| Base de dados | PostgreSQL, Docker Compose |
| Segurança implementada | BCrypt (`spring-security-crypto`) |
| Segurança planeada | Spring Security, JWT |
| Testes | JUnit, Mockito |
| Apoio ao desenvolvimento | Lombok, Git |

## Arquitetura

Monólito de um único módulo Maven, organizado segundo os princípios da Clean Architecture.

```text
src/main/java/com/diogofeio/certimanager/
├── domain/             # Modelos, regras de negócio e exceções
├── application/        # Casos de uso e portas
├── infrastructure/     # Adaptadores, persistência e configuração
└── api/                # Controllers e DTOs (a desenvolver)
```

As camadas interiores não dependem de Spring ou JPA. A infraestrutura implementa as portas da aplicação e regista os casos de uso como beans. A futura camada HTTP deverá apenas validar os pedidos, invocar casos de uso e converter resultados em respostas.

## Executar localmente

### Pré-requisitos

- JDK 21 (confirmar também o JDK usado pelo Maven).
- Docker com Docker Compose.
- Maven Wrapper incluído no projeto.

### 1. Configurar o ambiente

Cria o ficheiro `.env` na raiz do projeto, ao lado do `pom.xml`. Se existir um `.env.example`, utiliza-o como base. Preenche as variáveis de ligação ao PostgreSQL de acordo com o ficheiro Docker Compose e o `application.properties` do projeto.

Para a inicialização numa base de dados sem utilizadores, preenche também:

```dotenv
EQUIPA_INICIAL_DESIGNACAO=Desenvolvimento
CHEFE_INICIAL_NOME=Chefe inicial
CHEFE_INICIAL_EMAIL=chefe@example.com
CHEFE_INICIAL_PASSWORD=
```

Define uma palavra-passe própria antes do primeiro arranque (a regra atual exige pelo menos oito caracteres). Não publiques o `.env`, palavras-passe, hashes ou outros segredos no Git.

### 2. Iniciar a base de dados

```bash
docker compose up -d
docker compose ps
```

### 3. Iniciar a aplicação

```bash
./mvnw spring-boot:run
```

No primeiro arranque, se não existirem utilizadores, é criada a equipa inicial e o chefe. Em arranques seguintes, a inicialização não volta a criar os mesmos dados.

> Se utilizares uma base de dados criada antes de o registo sem equipa ser permitido, consulta a secção de atualização do esquema na [documentação técnica](docs/documentacao.md#atualizar-uma-base-de-dados-existente).

## Testes

Para executar os testes unitários de registo e adesão sem arrancar o Spring ou o PostgreSQL:

```bash
./mvnw test -Dtest=RegistarFuncionarioTest,AderirEquipaTest
```

Para executar toda a suite, incluindo eventuais testes que carreguem o contexto da aplicação, disponibiliza a base de dados e a configuração necessárias:

```bash
./mvnw test
```

## Documentação

- [Documentação técnica e funcional](docs/documentacao.md) — arquitetura, modelo, regras de negócio, configuração, testes e evolução prevista.

## Autor

Diogo Feio — 2026
