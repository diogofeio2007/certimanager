# CertiManager — Documentação técnica e funcional

[Voltar ao README](../README.md)

> Atualizada em 28 de dezembro de 2026. A documentação distingue a implementação atual das funcionalidades previstas. O backend ainda não disponibiliza o conjunto de endpoints REST planeado.

## Índice

- [Objetivos e âmbito](#objetivos-e-âmbito)
- [Arquitetura](#arquitetura)
- [Modelo de domínio e persistência](#modelo-de-domínio-e-persistência)
- [Casos de uso implementados](#casos-de-uso-implementados)
- [Configuração e execução](#configuração-e-execução)
- [Testes automatizados](#testes-automatizados)
- [Segurança](#segurança)
- [Funcionalidades e API planeadas](#funcionalidades-e-api-planeadas)
- [Estado do desenvolvimento](#estado-do-desenvolvimento)

## Objetivos e âmbito

O CertiManager pretende evitar que certificações profissionais de equipas de TI expirem sem acompanhamento. O backend será desenvolvido em Java 21 e Spring Boot 4, num único módulo Maven.

Objetivos de aprendizagem: aplicar Clean Architecture, aprender Java e Spring Boot em profundidade, separar o domínio da persistência, implementar autenticação e autorização e escrever testes de regras de negócio.

Nesta fase não estão previstos microserviços, CQRS, eventos, módulos Maven separados, várias empresas, múltiplas equipas por funcionário, uploads, emails, refresh tokens ou recuperação de palavra-passe. Um frontend React/TypeScript será considerado depois do backend principal.

## Arquitetura

### Organização por camadas

```text
com.diogofeio.certimanager/
├── domain/
│   ├── exception/
│   └── model/
├── application/
│   ├── port/out/
│   └── usecase/
├── infrastructure/
│   ├── config/
│   ├── persistence/
│   │   ├── adapter/
│   │   ├── entity/
│   │   ├── mapper/
│   │   └── repository/
│   └── security/
└── api/                         # Camada HTTP prevista
```

| Camada | Responsabilidade |
| --- | --- |
| `domain` | Modelos de domínio, invariantes, comportamentos e exceções. Sem Spring nem JPA. |
| `application` | Coordenação dos casos de uso, portas de saída, existência e unicidade de registos. Sem dependência direta do Spring. |
| `infrastructure` | Implementações das portas, persistência, hashing, configuração dos beans e integração com frameworks. |
| `api` | Futuras rotas HTTP, DTOs, Bean Validation e tradução de erros. Não deve conter regras de negócio. |

### Regra de dependências

```mermaid
flowchart TD
    API[API - futura] --> APP[Application]
    APP --> DOM[Domain]
    INF[Infrastructure] --> APP
    INF --> DOM
```

As setas representam dependências do código, não a ordem de execução. Os casos de uso dependem de interfaces próprias; é a infraestrutura que fornece as implementações.

### Portas e adaptadores

| Porta (`application.port.out`) | Implementação na infraestrutura |
| --- | --- |
| `EquipaRepository` | `EquipaRepositoryAdapter` |
| `UtilizadorRepository` | `UtilizadorRepositoryAdapter` |
| `PasswordHasher` | `PasswordHashBcrypt` |

Os adaptadores de persistência utilizam `EquipaJpaRepository` e `UtilizadorJpaRepository`, que estendem `JpaRepository`. Os mappers convertem os objetos de domínio em entidades JPA e vice-versa. `Optional` representa a possibilidade de um registo não existir.

```mermaid
flowchart LR
    UC[Caso de uso] --> PORT[Porta de repositório]
    AD[Adaptador JPA] -. implementa .-> PORT
    AD --> MAP[Mapper]
    AD --> JPA[Spring Data JPA]
    JPA --> DB[(PostgreSQL)]
```

### Injeção de dependências

Os casos de uso são classes Java simples, construídas por injeção de dependências pelo construtor. O Lombok reduz código repetitivo, mas não determina as regras de negócio.

`CasosDeUsoConfig` regista os casos de uso através de `@Bean`, ligando as portas às suas implementações concretas. `PasswordConfig` disponibiliza o `BCryptPasswordEncoder`. O Spring gere os objetos sem exigir `@Service` nos casos de uso.

Esta separação permite instanciar um caso de uso num teste sem carregar o contentor Spring.

## Modelo de domínio e persistência

### Utilizador

| Atributo | Tipo | Regra |
| --- | --- | --- |
| `idUtilizador` | `UUID` | Gerado pela aplicação e imutável. |
| `nome` | `String` | Obrigatório; espaços exteriores removidos. |
| `email` | `String` | Obrigatório, normalizado com `strip()` e `toLowerCase(Locale.ROOT)`; único. |
| `passwordHash` | `String` | Hash da palavra-passe; não guardar a palavra-passe original. |
| `perfil` | `Perfil` | `FUNCIONARIO` ou `CHEFE_EQUIPA`. |
| `idEquipa` | `UUID` | Pode ser nulo para funcionários; obrigatório para chefes. |

Operações principais:

- `criarFuncionario(nome, email, passwordHash)`: cria um funcionário sem equipa.
- `criarChefe(nome, email, passwordHash, idEquipa)`: cria um chefe com equipa obrigatória.
- `reconstituir(...)`: recupera um utilizador existente, preservando o seu UUID e perfil e aplicando as invariantes do domínio.
- `aderirEquipa(idEquipa)`: associa um funcionário a uma equipa; rejeita chefes, IDs nulos e funcionários que já tenham equipa.

A existência da equipa é verificada pela aplicação antes de chamar `aderirEquipa`. O domínio não consulta repositórios. O registo autónomo nunca aceita um perfil escolhido pelo utilizador.

### Equipa

| Atributo | Tipo | Regra |
| --- | --- | --- |
| `idEquipa` | `UUID` | Gerado pela aplicação. |
| `designacao` | `String` | Obrigatória. |
| `codigoAcesso` | `String` | Seis algarismos; gerado automaticamente e único na base de dados. |

`Equipa.criar(designacao)` gera o identificador e o código; `Equipa.reconstituir(...)` recupera os valores existentes. O código é texto para preservar zeros iniciais. A geração utiliza `SecureRandom`; o caso de uso de inicialização verifica colisões, com um máximo de dez tentativas. A restrição `UNIQUE` permanece a garantia final na base de dados.

A equipa não contém um atributo `chefeId`. O chefe é representado por um utilizador com perfil `CHEFE_EQUIPA` e o ID dessa equipa.

### Relação entre utilizador e equipa

```mermaid
erDiagram
    EQUIPA o|--o{ UTILIZADOR : integra
    EQUIPA {
        uuid id PK
        varchar designacao
        varchar codigo_acesso UK
    }
    UTILIZADOR {
        uuid id PK
        varchar nome
        varchar email UK
        varchar password_hash
        varchar perfil
        uuid equipa_id FK
    }
```

Um funcionário pertence a zero ou uma equipa. Um chefe tem exatamente uma equipa. Uma equipa pode estar associada a vários utilizadores. A condição de equipa obrigatória para o chefe é aplicada no domínio; a chave estrangeira aceita `NULL` na base de dados.

### Esquema relacional atual (resumo)

| Tabela | Coluna | Tipo | Restrições |
| --- | --- | --- | --- |
| `equipa` | `id` | `uuid` | PK |
| `equipa` | `designacao` | `varchar(120)` | NOT NULL |
| `equipa` | `codigo_acesso` | `varchar(6)` | NOT NULL, UNIQUE |
| `utilizador` | `id` | `uuid` | PK |
| `utilizador` | `nome` | `varchar(120)` | NOT NULL |
| `utilizador` | `email` | `varchar(254)` | NOT NULL, UNIQUE |
| `utilizador` | `password_hash` | `varchar(100)` | NOT NULL |
| `utilizador` | `perfil` | `varchar(20)` | NOT NULL, enum como texto |
| `utilizador` | `equipa_id` | `uuid` | FK para `equipa.id`, anulável |

O esquema resume a estrutura observada durante o desenvolvimento e a alteração posterior para permitir funcionários sem equipa. As entidades JPA e o esquema efetivo devem ser conferidos sempre que o modelo mudar.

### Separação domínio/JPA

`Utilizador` guarda apenas o UUID da equipa. `UtilizadorEntity` usa uma relação `@ManyToOne` opcional com `EquipaEntity`, com carregamento `LAZY`. O mapper e o adaptador tratam a ausência de equipa sem procurar referências JPA nulas. As entidades de domínio não precisam de anotações ou entidades JPA.

## Casos de uso implementados

### `CriarEquipaComChefe`

- Entradas: designação da equipa, nome, email e palavra-passe do chefe.
- Rejeita a criação inicial se já existirem utilizadores.
- Verifica a regra mínima da palavra-passe e gera um código de acesso, repetindo a tentativa se já existir.
- Guarda a equipa, gera o hash BCrypt e cria/guarda o chefe associado.
- Devolve o utilizador criado.

`DadosIniciais` implementa `ApplicationRunner`. Se a base já tiver utilizadores, não executa o caso de uso. Se estiver vazia, exige os dados iniciais configurados e executa o caso de uso dentro de `TransactionTemplate.executeWithoutResult()`. As duas escritas ficam na mesma transação; uma exceção que se propague para fora da transação provoca rollback.

Este fluxo pressupõe uma única instância a efetuar a inicialização. A verificação de contagem, por si só, não impede inicializações concorrentes.

### `RegistarFuncionario`

Assinatura: `Utilizador executar(String nome, String email, String password)`.

```mermaid
flowchart TD
    A[Dados de registo] --> B[Validar palavra-passe]
    B --> C[Gerar hash e criar funcionário]
    C --> D{Email normalizado já existe?}
    D -->|Sim| E[Rejeitar registo]
    D -->|Não| F[Guardar utilizador sem equipa]
    F --> G[Devolver utilizador]
```

O domínio valida e normaliza os atributos; a aplicação verifica a unicidade do email já normalizado. O perfil é sempre `FUNCIONARIO` e `idEquipa` começa a `null`. A palavra-passe é validada antes do hashing; o comprimento mínimo atual é de oito caracteres. Nesta implementação, o hash é gerado antes da verificação de email duplicado, uma opção de simplicidade conhecida. A restrição única do PostgreSQL protege contra duplicações mesmo se duas verificações concorrerem.

### `AderirEquipa`

Assinatura: `Utilizador executar(UUID idUtilizador, String codigoAcesso)`.

```mermaid
flowchart TD
    A[ID do funcionário e código] --> B[Validar argumentos]
    B --> C{Utilizador existe?}
    C -->|Não| D[NaoEncontrado]
    C -->|Sim| E{Equipa existe?}
    E -->|Não| D
    E -->|Sim| F[Executar utilizador.aderirEquipa]
    F --> G{Regras de adesão cumpridas?}
    G -->|Não| H[RegraDeNegocioViolada]
    G -->|Sim| I[Guardar utilizador atualizado]
```

O código deve conter exatamente seis algarismos. O caso de uso procura o utilizador pelo UUID e a equipa pelo código, usando `orElseThrow()` para tratar a inexistência de registos. A entidade aplica as regras de adesão. O identificador do utilizador não muda; o repositório recebe o objeto atualizado.

Quando a API for criada, o UUID do utilizador deverá ser obtido da autenticação, e não de um ID arbitrário enviado pelo cliente. A proteção contra tentativas repetidas de códigos e adesões concorrentes fica por implementar.

## Configuração e execução

Os comandos seguintes pressupõem execução na raiz do projeto, com JDK 21 e Docker Compose disponíveis.

```bash
./mvnw -version
docker compose up -d
./mvnw spring-boot:run
```

### Variáveis de ambiente

A configuração do PostgreSQL deve usar os nomes definidos no Docker Compose e no `application.properties` do repositório. As variáveis de inicialização conhecidas são:

| Variável | Propriedade Spring | Finalidade |
| --- | --- | --- |
| `EQUIPA_INICIAL_DESIGNACAO` | `certimanager.inicial.equipa.designacao` | Designação da equipa inicial. |
| `CHEFE_INICIAL_NOME` | `certimanager.inicial.chefe.nome` | Nome do chefe. |
| `CHEFE_INICIAL_EMAIL` | `certimanager.inicial.chefe.email` | Email do chefe. |
| `CHEFE_INICIAL_PASSWORD` | `certimanager.inicial.chefe.password` | Palavra-passe inicial (em claro na configuração local, nunca na base de dados). |

O projeto utiliza `spring.config.import=optional:file:.env[.properties]` para ler o `.env` como configuração externa. O caminho é relativo ao diretório de trabalho. O ficheiro é opcional, mas uma propriedade sem valor por omissão ainda pode impedir o arranque. Recomenda-se utilizar placeholders com valor vazio por omissão nas quatro propriedades iniciais, para que as validações de `DadosIniciais` controlem a ausência de configuração quando não existirem utilizadores.

Manter `.env` fora do controlo de versões; um eventual `.env.example` deve conter apenas nomes e valores fictícios ou vazios. `JWT_SEGREDO` será necessário quando a funcionalidade JWT for implementada.

### Atualizar uma base de dados existente

O esquema inicial exigia uma equipa para todos os utilizadores. Após alterar a relação JPA para opcional, uma base de dados de desenvolvimento que ainda tenha a restrição `NOT NULL` pode necessitar de uma alteração explícita. Confirma primeiro o esquema com `\d utilizador` no `psql` e preserva os dados existentes.

Se a coluna `equipa_id` ainda estiver como `NOT NULL`, executa na base de dados correta:

```sql
ALTER TABLE utilizador ALTER COLUMN equipa_id DROP NOT NULL;
```

A alteração permite funcionários sem equipa e mantém a chave estrangeira. Não é necessário apagar ou recriar a base de dados. Confirma novamente com `\d utilizador`. O projeto usa `ddl-auto=update` durante o desenvolvimento; não assumir que o Hibernate remove automaticamente uma restrição existente. Uma estratégia de migrações versionadas poderá ser introduzida mais tarde.

### Maven e Lombok

A compilação usa Java 21. O `maven-compiler-plugin` deve configurar o Lombok em `annotationProcessorPaths`, reutilizando a versão gerida pelo Spring Boot. Esta configuração resolveu a falha observada em que getters e construtores não eram gerados durante a compilação.

O aviso do Mockito sobre o carregamento dinâmico de um Java Agent não é uma falha de teste. A configuração explícita através do Maven Surefire fica como melhoria do ambiente de testes, caso ainda não esteja aplicada.

## Testes automatizados

Os testes unitários dos casos de uso utilizam JUnit e Mockito, com dependências simuladas (`@Mock`) e o caso de uso real (`@InjectMocks`). Não dependem do PostgreSQL, Docker ou contexto Spring. Os mocks não verificam a persistência real; os testes de integração complementam estes testes.

### Padrão AAA

| Etapa | Descrição | Exemplos |
| --- | --- | --- |
| Arrange | Preparar objetos, argumentos e respostas dos mocks. | `when()`, `thenReturn()`, `Optional.of()`, `Optional.empty()` |
| Act | Executar o caso de uso real. | `executar()` |
| Assert | Verificar o resultado, exceções e interações. | `assertEquals()`, `assertThrows()`, `verify()`, `never()` |

### Cenários implementados

| Classe | Cenário | Resultado esperado |
| --- | --- | --- |
| `RegistarFuncionarioTest` | Registo válido | Funcionário criado sem equipa, com email normalizado e hash; repositório chamado. |
| `RegistarFuncionarioTest` | Email duplicado | Regra violada; não guarda. |
| `RegistarFuncionarioTest` | Palavra-passe inválida | Regra violada; nenhuma dependência utilizada. |
| `AderirEquipaTest` | Adesão válida | Mesmo utilizador associado à equipa e guardado. |
| `AderirEquipaTest` | Utilizador inexistente | `NaoEncontrado`; equipa não pesquisada e utilizador não guardado. |
| `AderirEquipaTest` | Equipa inexistente | `NaoEncontrado`; utilizador permanece sem equipa. |
| `AderirEquipaTest` | Funcionário com equipa | Regra violada; não guarda. |
| `AderirEquipaTest` | Tentativa de adesão por chefe | Regra violada; não guarda. |

Oito testes unitários foram escritos para estes dois casos de uso. A execução final conjunta deve ser confirmada antes de anunciar que todos passaram.

```bash
# Apenas os dois casos de uso
./mvnw test -Dtest=RegistarFuncionarioTest,AderirEquipaTest

# Suite completa (pode necessitar de PostgreSQL e configuração)
./mvnw test
```

Também foram efetuadas verificações de desenvolvimento da criação inicial, reinicialização idempotente e rollback, e da gravação/recuperação de funcionários sem equipa. Não existe ainda uma suite abrangente de integração e segurança.

## Segurança

### Implementada

- `PasswordHasher` define `gerarHash()` e `verificar()`; `PasswordHashBcrypt` utiliza BCrypt.
- As palavras-passe são transformadas em hashes antes de persistir utilizadores.
- O perfil do funcionário é definido pelo domínio, não pelo pedido.
- A adesão exige um código existente e protege a associação já estabelecida nas regras do domínio.

### Planeada

- Login com email e palavra-passe; emitir JWT com validade inicial de 60 minutos, sem refresh token, e verificar assinatura e expiração.
- Segredo de assinatura externo à aplicação (HS256 previsto no desenho); usar uma chave apropriada, não uma palavra-passe humana ou um segredo publicado.
- Spring Security sem sessões, principal autenticado e autorização nos casos de uso.
- DTOs de resposta sem palavras-passe, hashes ou códigos privados de outras equipas.
- Limitação de tentativas de login e adesão; o código numérico de seis algarismos não substitui autenticação.
- Tratamento controlado de duplicações e condições de concorrência na API.

A presença de `spring-security-crypto` no Maven não significa que a autenticação e autorização HTTP estejam implementadas.

## Funcionalidades e API planeadas

As decisões abaixo são o desenho da funcionalidade futura, não um contrato HTTP já disponível.

### Registo e autenticação

O registo público deve aceitar nome, email e palavra-passe, sem código de equipa nem perfil. Após obter a conta e autenticar-se, o funcionário pode aderir através do código. Não está prevista a criação de contas de funcionários pelo chefe. A mudança ou saída de equipa fica fora desta versão até nova decisão.

### Certificados e catálogo

- Tipo de certificado: nome, emissor e validade típica opcional em meses.
- Certificado: titular, tipo, data de obtenção, data de validade opcional e código de credencial opcional.
- A data de obtenção não pode estar no futuro. A validade não pode ser anterior à obtenção.
- Se nenhuma validade for indicada e o tipo tiver validade típica, prevê-se calcular a validade a partir da data de obtenção.
- A data atual deverá ser fornecida por uma porta `Relogio` para permitir testes determinísticos.
- A renovação cria um novo registo do mesmo tipo; o anterior permanece no histórico. Por omissão, as listagens apresentam o mais recente de cada tipo por titular.

O estado não será guardado na base de dados; será calculado dinamicamente:

| Estado | Regra prevista |
| --- | --- |
| `SEM_EXPIRACAO` | Não existe data de validade. |
| `EXPIRADO` | A data de validade é anterior a hoje. |
| `A_EXPIRAR` | A validade é hoje ou está dentro da janela de aviso (60 dias por omissão, configurável). |
| `VALIDO` | A validade é posterior à janela de aviso. |

### Permissões previstas

| Ação | Funcionário | Chefe de equipa |
| --- | --- | --- |
| Criar a própria conta de funcionário | Sim, através do fluxo público | O fluxo público cria apenas funcionários |
| Aderir a uma equipa | Só se ainda não tiver equipa | Não |
| Consultar os próprios dados | Sim | Sim |
| Gerir certificados próprios | Sim | Sim |
| Gerir certificados de outros utilizadores | Não | Apenas membros da própria equipa |
| Consultar tipos de certificado | Sim | Sim |
| Criar tipos de certificado | Não | Sim |
| Consultar certificados de outra equipa | Não | Não |

A gestão de certificados próprios por um funcionário sem equipa é uma proposta coerente com o registo autónomo, mas ainda deve ser confirmada antes da implementação das regras de certificados. O acesso do chefe nunca deve incluir funcionários sem equipa ou de outras equipas.

### Endpoints previstos

| Método | Rota prevista | Acesso |
| --- | --- | --- |
| POST | `/auth/registo` | Público; cria um funcionário sem equipa |
| POST | `/auth/login` | Público |
| POST | `/equipa/aderir` | Funcionário autenticado sem equipa |
| GET | `/funcionarios/me` | Autenticado |
| GET | `/tipos-certificado` | Autenticado |
| POST | `/tipos-certificado` | Chefe |
| POST | `/certificados` | Titular ou chefe autorizado |
| GET | `/certificados/meus` | Autenticado |
| GET | `/equipa/certificados` | Chefe |
| GET | `/certificados/{id}` | Titular ou chefe autorizado |
| PUT | `/certificados/{id}` | Titular ou chefe autorizado |
| DELETE | `/certificados/{id}` | Titular ou chefe autorizado |
| GET | `/certificados/a-expirar?dias=60` | Autenticado, respeitando o âmbito de acesso |

A rota `/equipa/aderir` é uma proposta para o futuro endpoint de adesão; o nome definitivo ainda poderá ser ajustado. Os códigos HTTP, DTOs e exemplos de pedidos devem ser documentados quando os controllers existirem. Pretende-se utilizar Bean Validation nos DTOs e um tratamento centralizado de erros (`ProblemDetail`), distinguindo pedidos inválidos (400), autenticação inválida (401), acesso negado (403) e recursos inexistentes (404). O tratamento de conflitos de unicidade será decidido e documentado com a API.

## Estado do desenvolvimento

| Etapa | Estado |
| --- | --- |
| 1.1 Modelos de domínio e exceções de utilizadores/equipas | Implementada |
| 1.2 Persistência e repositórios | Implementada |
| 1.3 Inicialização da equipa e chefe; BCrypt | Implementada |
| 1.4 Registo autónomo de funcionários | Implementada; três testes unitários escritos |
| 1.5 Adesão a uma equipa | Implementada; cinco testes unitários escritos, confirmação final da suite pendente |
| Autenticação JWT e Spring Security | Planeada |
| Endpoints de registo, adesão e perfil | Planeados |
| Tipos de certificado | Planeados |
| Gestão de certificados e histórico | Planeada |
| Consulta de certificados a expirar | Planeada |
| Frontend React/TypeScript | Fase posterior |

A documentação deve ser atualizada à medida que cada funcionalidade for concluída, incluindo endpoints efetivamente disponíveis, alterações de esquema, novas decisões e resultados de testes. Não assinalar funcionalidades HTTP como concluídas apenas por existir o respetivo caso de uso.
