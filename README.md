# GSB — Genomics and Species Bioinformatics API

![Java](https://img.shields.io/badge/Java-25%20LTS-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-19%20Alpine-4169E1?logo=postgresql&logoColor=white)
![Flyway](https://img.shields.io/badge/Flyway-Migrations-CC0200?logo=flyway&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Multi--Stage-2496ED?logo=docker&logoColor=white)
![OpenAPI](https://img.shields.io/badge/OpenAPI-Swagger%20UI-85EA2D?logo=swagger&logoColor=black)

API REST em **Java 25 + Spring Boot 4** voltada ao domínio de **bioinformática e genômica**, projetada para gerenciar espécies, montagens de genomas, tags (`N:N`), sequências de DNA (com parsing multi-FASTA, cálculo automático de `%GC`, fita reversa complementar DNA/RNA e busca de motivos por RegEx) e análises genômicas com parâmetros flexíveis em **PostgreSQL `JSONB`** e agregações comparativas.

---

## Principais Funcionalidades & Decisões Técnicas

- **Modelagem Relacional + `JSONB` (PostgreSQL 19):** schema versionado com **Flyway** (`V1__create_initial_schema.sql`), `ddl-auto=validate`, `open-in-view=false`, integridade referencial (`ON DELETE RESTRICT` em espécies com genomas; `ON DELETE CASCADE` em sequências/análises/tags) e índice **GIN** sobre `analises.parametros`.
- **Consultas Dinâmicas & Agregações:** filtros combináveis e paginados via Spring Data JPA 4 (`Specification.unrestricted()` com `Join` + `distinct` em relacionamento `N:N`), além de agregações JPQL (`COUNT`, `AVG`, `MIN`, `MAX` com *constructor expression*) em `/api/v1/analises/comparativo` e `/api/v1/estatisticas/resumo`.
- **Motor de Bioinformática (`DnaUtils`):** normalização e validação de nucleotídeos (`A, T, C, G, N, U`), cálculo preciso de `%GC` com `BigDecimal`, geração de fita reversa complementar (DNA e transcrição para RNA), parser **multi-FASTA** e busca de motivos genéticos por **RegEx** com coordenadas **1-based** (convenção biológica).
- **Importação em Lote Resiliente:** upload `multipart/form-data` para **CSV de genomas** e **multi-FASTA de sequências**, validando duplicidades internas/no banco linha a linha e devolvendo um relatório estruturado de sucessos e erros sem derrubar o lote inteiro.
- **Erros Padronizados (RFC 7807):** `GlobalExceptionHandler` devolvendo `ProblemDetail` (`400`, `404`, `409`) para erros de domínio, Bean Validation, payloads/enums inválidos e violações de integridade de dados.
- **Pronta para Produção & CI:** `Dockerfile` multi-stage (JDK 25 → JRE 25 Alpine, usuário não-root, `-XX:MaxRAMPercentage=75.0`), `docker-compose.yml` com `healthcheck`, **81 testes unitários** (JUnit 5 + Mockito) e pipeline **GitHub Actions CI** com service container PostgreSQL 19 validando testes unitários, `@SpringBootTest`, Flyway e empacotamento `.jar`.

---

## Modelo de Dados

```mermaid
erDiagram
    ESPECIES ||--o{ GENOMAS : possui
    GENOMAS ||--o{ SEQUENCIAS : contem
    GENOMAS ||--o{ ANALISES : registra
    GENOMAS }o--o{ TAGS : classifica

    ESPECIES {
        bigint id PK
        varchar nome_cientifico UK
        varchar genero
        varchar classe_taxonomica
        varchar estilo_vida
    }
    GENOMAS {
        bigint id PK
        bigint especie_id FK
        varchar codigo_acesso UK
        bigint tamanho_bp
        numeric conteudo_gc_percent
        varchar status
    }
    TAGS {
        bigint id PK
        varchar nome UK
        varchar descricao
    }
    SEQUENCIAS {
        bigint id PK
        bigint genoma_id FK
        varchar identificador
        text sequencia_dna
        int tamanho_bp
        numeric conteudo_gc_percent
    }
    ANALISES {
        bigint id PK
        bigint genoma_id FK
        varchar ferramenta
        varchar tipo_analise
        varchar status
        numeric proporcao_afetada_percent
        jsonb parametros
    }
```

---

## Stack

| Camada | Tecnologia |
| :--- | :--- |
| Linguagem & Framework | Java 25 LTS, Spring Boot 4.2.0, Spring Web MVC |
| Persistência | Spring Data JPA 4, Hibernate (`ddl-auto=validate`, `SqlTypes.JSON`), PostgreSQL 19 Alpine |
| Migrations | Flyway (`spring-boot-starter-flyway` + `flyway-database-postgresql`) |
| Validação & Docs | Jakarta Bean Validation, Springdoc OpenAPI `3.2.1` (`/swagger-ui.html`), Spring Actuator |
| Testes & CI | JUnit 5, Mockito, Spring Test (`MockMultipartFile`), GitHub Actions |
| Containers | Docker (multi-stage Eclipse Temurin 25 Alpine) + Docker Compose |

---

## Como Executar

### Pré-requisitos
- **Docker** e **Docker Compose** *(para rodar tudo em containers)*
- *(Opcional — modo desenvolvimento local)* **JDK 25** (o projeto já inclui o Maven Wrapper `mvnw` / `mvnw.cmd`)

### 1. Subindo a stack completa com Docker (recomendado)

```bash
# 1. Crie o arquivo .env a partir do modelo
cp .env.example .env

# 2. Construa a imagem da API e suba PostgreSQL + API
docker compose up --build
```

Após subir, acesse:
- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **Healthcheck (Actuator):** http://localhost:8080/actuator/health

Para encerrar preservando os dados do banco:
```bash
docker compose down
```

### 2. Modo desenvolvimento local (IDE + PostgreSQL no Docker)

```bash
# Suba apenas o PostgreSQL (porta 5433)
docker compose up -d postgres

# Execute a API localmente
./mvnw spring-boot:run
# No Windows PowerShell: .\mvnw.cmd spring-boot:run
```

---

## Endpoints da API (`/api/v1`)

### Espécies
| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `POST` | `/api/v1/especies` | Cadastra nova espécie (`201 Created` + `Location`) |
| `GET` | `/api/v1/especies` | Lista paginada com filtros (`classeTaxonomica`, `estiloVida`, `q`) |
| `GET` | `/api/v1/especies/{id}` | Busca espécie por ID |
| `PUT` | `/api/v1/especies/{id}` | Atualiza dados da espécie |
| `DELETE` | `/api/v1/especies/{id}` | Remove espécie (`409` se houver genomas vinculados) |

### Genomas, Tags (`N:N`) e Importação CSV
| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `POST` | `/api/v1/genomas` | Cadastra genoma vinculado a uma espécie (`status` inicial `BRUTO`) |
| `GET` | `/api/v1/genomas` | Lista paginada com filtros (`especieId`, `status`, `gcMin`, `gcMax`, `tag`, `q`) |
| `GET` | `/api/v1/genomas/{id}` | Busca genoma por ID (incluindo lista de tags) |
| `PUT` | `/api/v1/genomas/{id}` | Atualiza metadados do genoma |
| `PATCH` | `/api/v1/genomas/{id}/status` | Altera status (`BRUTO`, `VALIDADO`, `ARQUIVADO`) |
| `DELETE` | `/api/v1/genomas/{id}` | Remove genoma (`CASCADE` em sequências, análises e vínculos de tags) |
| `POST` | `/api/v1/genomas/{genomaId}/tags` | Associa tag ao genoma (cria ou reutiliza tag existente normalizada) |
| `DELETE` | `/api/v1/genomas/{genomaId}/tags/{tagId}` | Desvincula tag do genoma |
| `POST` | `/api/v1/genomas/importar-csv` | Upload `.csv` (`multipart/form-data`, campo `arquivo`) em lote |

### Sequências de DNA & Bioinformática
| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `POST` | `/api/v1/genomas/{genomaId}/sequencias` | Cadastra sequência validando DNA e calculando `tamanhoBp` e `%GC` |
| `POST` | `/api/v1/genomas/{genomaId}/sequencias/importar-fasta` | Upload multi-FASTA (`multipart/form-data`, campo `arquivo`) |
| `GET` | `/api/v1/genomas/{genomaId}/sequencias` | Lista paginada de sequências de um genoma |
| `GET` | `/api/v1/sequencias/{id}` | Busca sequência por ID |
| `DELETE` | `/api/v1/sequencias/{id}` | Remove sequência |
| `GET` | `/api/v1/sequencias/{id}/fita-complementar?paraRna=false` | Calcula fita reversa complementar (DNA ou RNA quando `paraRna=true`) |
| `GET` | `/api/v1/sequencias/{id}/buscar-motivo?motivo=...` | Busca ocorrências de motivo por RegEx (posições 1-based) |

### Análises (`JSONB`) e Estatísticas
| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `POST` | `/api/v1/genomas/{genomaId}/analises` | Registra análise com `parametros` JSONB e cálculo automático de `%` afetada |
| `GET` | `/api/v1/analises` | Lista paginada com filtros (`genomaId`, `ferramenta`, `tipoAnalise`, `status`) |
| `GET` | `/api/v1/analises/{id}` | Busca análise por ID |
| `DELETE` | `/api/v1/analises/{id}` | Remove análise |
| `GET` | `/api/v1/analises/comparativo` | Agregações (`COUNT`, `AVG`, `MIN`, `MAX`) agrupadas por ferramenta, tipo e estilo de vida |
| `GET` | `/api/v1/estatisticas/resumo` | Resumo consolidado do acervo (totais, genomas por status e médias de tamanho/`%GC`) |

---

## Exemplos de Uso

### 1. Importação de Genomas via CSV (`POST /api/v1/genomas/importar-csv`)
```csv
nome_cientifico,codigo_acesso,tamanho_bp,conteudo_gc_percent,n50_bp,quantidade_contigs,ano_publicacao,fonte
Ascochyta koolunga,GCA_90000001.1,38500000,51.25,1200000,42,2023,NCBI
Ascochyta koolunga,GCA_90000002.1,39100000,50.80,,,,JGI
```

### 2. Importação Multi-FASTA (`POST /api/v1/genomas/{genomaId}/sequencias/importar-fasta`)
```fasta
>scaffold_1 Ascochyta koolunga chr1
ATGCGATCGATCGATCGATC
>scaffold_2 contig 2
GGCCGAATTCCCGG
```

### 3. Registro de Análise com `JSONB` (`POST /api/v1/genomas/{genomaId}/analises`)
```json
{
  "ferramenta": "RIPper",
  "versaoFerramenta": "1.0",
  "tipoAnalise": "RIP",
  "janelasInvestigadas": 1000,
  "janelasAfetadas": 125,
  "parametros": {
    "windowSize": 1000,
    "slideSize": 500,
    "minProduct": 1.1,
    "maxSubstrate": 0.75
  }
}
```
*(Quando `proporcaoAfetadaPercent` é omitido e ambas as janelas são informadas, a API calcula automaticamente `12.500`.)*

---

## Testes

O projeto conta com **81 testes unitários** cobrindo serviços e algoritmos de bioinformática (`EspecieServiceTest`, `GenomaServiceTest`, `DnaUtilsTest`, `SequenciaServiceTest`, `AnaliseServiceTest` e `EstatisticaServiceTest`), além de `GsbApplicationTests` (`@SpringBootTest`).

```bash
# Todos os testes (requer PostgreSQL ativo na porta 5433)
./mvnw test

# Apenas testes unitários (sem depender do banco/Docker)
./mvnw test -Dtest="!GsbApplicationTests"
```

No Windows PowerShell:
```powershell
.\mvnw.cmd test "-Dtest=!GsbApplicationTests"
```

---

## Estrutura do Projeto

```text
src/main/java/com/lucasmorialdo/gsb/
├── common/exception/   # CustomException, GlobalExceptionHandler (ProblemDetail RFC 7807)
├── especie/            # CRUD + filtros dinâmicos de espécies
├── genoma/             # CRUD, status, tags N:N e importação CSV
├── sequencia/          # DnaUtils (%GC, reversa complementar, FASTA, RegEx) + API REST
├── analise/            # Análises com JSONB + comparativo agregado JPQL
└── estatisticas/       # Resumo consolidado do acervo
```

---

## Próximos Passos (Roadmap)

- [ ] Repositório complementar com **Servidor MCP em Python (`FastMCP` + `httpx`)** expondo os endpoints da API GSB como ferramentas para agentes de IA.
