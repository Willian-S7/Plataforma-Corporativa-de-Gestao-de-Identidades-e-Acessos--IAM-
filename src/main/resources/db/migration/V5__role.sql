CREATE TABLE role(
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    codigo VARCHAR(100) NOT NULL UNIQUE,
    nome VARCHAR(100) NOT NULL,
    descricao VARCHAR(255) NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    data_criacao TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_codigo_normalizado CHECK (codigo = UPPER(TRIM(codigo))),
    CONSTRAINT chk_codigo_formato CHECK (codigo ~ '^[A-Z0-9_]+$'),
    CONSTRAINT chk_nome CHECK (TRIM(nome) <> ''),
    CONSTRAINT chk_descricao CHECK (TRIM(descricao) <> '')
);