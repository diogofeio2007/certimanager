# Gestão de Certificados

API REST para gerir certificados profissionais (AWS, Azure, Scrum, etc.) de equipas de TI, garantindo visibilidade sobre datas de expiração e histórico de renovações.

> **Estado do projeto:** Em desenvolvimento

## Índice

- [Objetivo e Contexto](#objetivo-e-contexto)
- [Arquitetura](#arquitetura)
- [Regras de Negócio e Permissões](#regras-de-negócio-e-permissões)
- [Stack Tecnológica](#stack-tecnológica)
- [Arrancar Base de Dados](#arrancar-base-de-dados)

---

## Objetivo e Contexto

Evitar que certificados profissionais expirem ou se percam sem acompanhamento. Os funcionários registam e acompanham as suas certificações, enquanto os chefes de equipa têm visibilidade e gestão sobre os certificados de toda a equipa.

Este repositório tem também um forte foco de aprendizagem: aplicar **Clean Architecture** na prática em Java/Spring Boot (sem acoplar o domínio a frameworks), implementar autenticação com JWT e garantir qualidade.

---

## Arquitetura

O projeto segue um monólito modular organizado por pacotes:

```text
certificados/
├── domain/            # Regras puras (sem dependências de Spring ou JPA)
├── application/       # Casos de uso e portas (interfaces)
├── infrastructure/    # Adaptadores tecnológicos
└── api/               # Controladores finos, DTOs, Bean Validation
```

**Regra de dependência:** `api → application → domain`, e `infrastructure` implementa as interfaces definidas nas camadas interiores.

---

## Regras de Negócio e Permissões

### Regras principais
* **Datas:** A data de obtenção não pode estar no futuro e a validade não pode ser anterior à obtenção. Caso o tipo de certificado tenha validade típica e nenhuma data seja indicada, o domínio calcula-a automaticamente.
* **Estado calculado:** Nunca é guardado na base de dados; é derivado dinamicamente a partir de uma porta `Relogio`: `SEM_EXPIRACAO`, `VALIDO`, `A_EXPIRAR` (≤ 60 dias por omissão, configurável) ou `EXPIRADO`.
* **Renovação:** Renovar cria um novo registo do mesmo tipo; o anterior mantém-se como histórico (as listagens mostram o mais recente por omissão).

### Matriz de permissões

| Ação | Funcionário | Chefe de Equipa |
| :--- | :---: | :---: |
| Ver / gerir certificados | Apenas os seus | Os seus e os da sua equipa |
| Consultar tipos de certificado | Sim | Sim |
| Criar tipos de certificado | Não | Sim |
| Criar contas de funcionários | Não | Sim (na sua equipa) |

---

## Stack Tecnológica

* **Linguagem & Framework:** Java 21+, Spring Boot 3+
* **Segurança:** Spring Security, JWT, BCrypt
* **Base de Dados:** PostgreSQL, Spring Data JPA
* **Testes:** Junit, Mockito
___

## Arrancar Base de Dados

Para arrancar a base de dados, garante primeiro que o ficheiro `.env` existe na raiz do projeto (com as variáveis esperadas pelo Postgres) e corre `docker compose up -d`. O contentor fica a correr em segundo plano pronto a aceitar ligações.
___

© 2026 Certimanager · Diogo Feio
