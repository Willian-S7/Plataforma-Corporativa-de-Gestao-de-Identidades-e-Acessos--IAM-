CREATE TABLE token_recuperacao_senha(
    id UUID PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    token_hash VARCHAR(100) UNIQUE NOT NULL,
    criado_em TIMESTAMPTZ NOT NULL,
    expira_em TIMESTAMPTZ NOT NULL,
    utilizado_em TIMESTAMPTZ,
    revogado_em TIMESTAMPTZ,

    CONSTRAINT fk_token_recuperacao_senha_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id),
    CONSTRAINT chk_expira_em CHECK (expira_em > criado_em),
    CONSTRAINT chk_utilizado_apos_criado CHECK (utilizado_em IS NULL OR utilizado_em >= criado_em),
    CONSTRAINT chk_utilizado_antes CHECK (utilizado_em IS NULL OR utilizado_em < expira_em),
    CONSTRAINT chk_token_hash CHECK (TRIM(token_hash) <> ''),
    CONSTRAINT chk_revogado_apos_criacao CHECK (revogado_em IS NULL OR revogado_em >= criado_em),
    CONSTRAINT chk_utilizado_ou_revogado CHECK (utilizado_em IS NULL OR revogado_em IS NULL)
);

CREATE INDEX idx_token_recuperacao_usuario_id ON token_recuperacao_senha(usuario_id);