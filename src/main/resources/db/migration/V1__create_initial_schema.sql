-- V1: Schema inicial do GSB (Genomics and Species Bioinformatics)

CREATE TABLE especies (
    id                BIGSERIAL PRIMARY KEY,
    nome_cientifico   VARCHAR(150) NOT NULL UNIQUE,
    genero            VARCHAR(100) NOT NULL,
    classe_taxonomica VARCHAR(100) NOT NULL,
    estilo_vida       VARCHAR(30)  NOT NULL
        CHECK (estilo_vida IN ('PATOGENO', 'SAPROBIO', 'ENDOFITICO', 'SIMBIONTE', 'OUTRO')),
    descricao         TEXT,
    criado_em         TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    atualizado_em     TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE genomas (
    id                  BIGSERIAL PRIMARY KEY,
    especie_id          BIGINT       NOT NULL REFERENCES especies(id) ON DELETE RESTRICT,
    codigo_acesso       VARCHAR(60)  NOT NULL UNIQUE,
    tamanho_bp          BIGINT       NOT NULL CHECK (tamanho_bp > 0),
    conteudo_gc_percent NUMERIC(5,2) NOT NULL CHECK (conteudo_gc_percent >= 0 AND conteudo_gc_percent <= 100),
    n50_bp              BIGINT       CHECK (n50_bp IS NULL OR n50_bp > 0),
    quantidade_contigs  INTEGER      CHECK (quantidade_contigs IS NULL OR quantidade_contigs > 0),
    ano_publicacao      INTEGER      CHECK (ano_publicacao IS NULL OR ano_publicacao BETWEEN 1990 AND 2100),
    fonte               VARCHAR(100),
    status              VARCHAR(20)  NOT NULL DEFAULT 'BRUTO'
        CHECK (status IN ('BRUTO', 'VALIDADO', 'ARQUIVADO')),
    criado_em           TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    atualizado_em       TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE sequencias (
    id                  BIGSERIAL PRIMARY KEY,
    genoma_id           BIGINT       NOT NULL REFERENCES genomas(id) ON DELETE CASCADE,
    identificador       VARCHAR(100) NOT NULL,
    cabecalho           VARCHAR(255),
    sequencia_dna       TEXT         NOT NULL,
    tamanho_bp          INTEGER      NOT NULL CHECK (tamanho_bp > 0),
    conteudo_gc_percent NUMERIC(5,2) NOT NULL CHECK (conteudo_gc_percent >= 0 AND conteudo_gc_percent <= 100),
    criado_em           TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_sequencias_genoma_identificador UNIQUE (genoma_id, identificador)
);

CREATE TABLE analises (
    id                        BIGSERIAL PRIMARY KEY,
    genoma_id                 BIGINT       NOT NULL REFERENCES genomas(id) ON DELETE CASCADE,
    ferramenta                VARCHAR(100) NOT NULL,
    versao_ferramenta         VARCHAR(40),
    tipo_analise              VARCHAR(60)  NOT NULL,
    status                    VARCHAR(20)  NOT NULL DEFAULT 'CONCLUIDA'
        CHECK (status IN ('PENDENTE', 'EM_EXECUCAO', 'CONCLUIDA', 'ERRO')),
    janelas_investigadas      INTEGER      CHECK (janelas_investigadas IS NULL OR janelas_investigadas >= 0),
    janelas_afetadas          INTEGER      CHECK (janelas_afetadas IS NULL OR janelas_afetadas >= 0),
    proporcao_afetada_percent NUMERIC(6,3) CHECK (proporcao_afetada_percent IS NULL OR (proporcao_afetada_percent >= 0 AND proporcao_afetada_percent <= 100)),
    parametros                JSONB        NOT NULL DEFAULT '{}'::jsonb,
    executado_em              TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE tags (
    id        BIGSERIAL PRIMARY KEY,
    nome      VARCHAR(60) NOT NULL UNIQUE,
    descricao VARCHAR(255)
);

CREATE TABLE genoma_tags (
    genoma_id BIGINT NOT NULL REFERENCES genomas(id) ON DELETE CASCADE,
    tag_id    BIGINT NOT NULL REFERENCES tags(id) ON DELETE CASCADE,
    PRIMARY KEY (genoma_id, tag_id)
);

-- Índices para consultas e junções frequentes
CREATE INDEX idx_especies_classe_estilo ON especies (classe_taxonomica, estilo_vida);
CREATE INDEX idx_genomas_especie_id     ON genomas (especie_id);
CREATE INDEX idx_genomas_status_gc      ON genomas (status, conteudo_gc_percent);
CREATE INDEX idx_sequencias_genoma_id   ON sequencias (genoma_id);
CREATE INDEX idx_analises_genoma_id     ON analises (genoma_id);
CREATE INDEX idx_analises_parametros    ON analises USING GIN (parametros);
