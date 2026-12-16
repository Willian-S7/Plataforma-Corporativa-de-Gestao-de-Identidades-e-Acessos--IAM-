CREATE TABLE refresh_token (
    id UUID PRIMARY KEY NOT NULL,
    sessao_id UUID NOT NULL,
    token_hash VARCHAR(255) NOT NULL UNIQUE,
    emitido_em TIMESTAMPTZ NOT NULL,
    expira_em TIMESTAMPTZ NOT NULL,
    utilizado_em TIMESTAMPTZ,
    substituido_por UUID,

    CONSTRAINT fk_refresh_token_sessao_autenticacao FOREIGN KEY (sessao_id) REFERENCES sessao_autenticacao(id),
    CONSTRAINT fk_refresh_token_refresh_token FOREIGN KEY (substituido_por) REFERENCES refresh_token(id),
    CONSTRAINT chk_expira_em CHECK (expira_em > emitido_em),
    CONSTRAINT chk_token_hash CHECK (TRIM(token_hash) <> ''),
    CONSTRAINT chk_utilizado_apos_emissao CHECK (utilizado_em IS NULL OR utilizado_em >= emitido_em),
    CONSTRAINT chk_utilizado_antes CHECK (utilizado_em IS NULL OR utilizado_em < expira_em),
    CONSTRAINT chk_substituido_diferente CHECK (substituido_por <> id),
    CONSTRAINT chk_substituido_ja_utilizado CHECK (substituido_por IS NULL OR utilizado_em IS NOT NULL)
);

CREATE INDEX idx_refresh_token_sessao_id ON refresh_token(sessao_id);

CREATE INDEX idx_refresh_token_substituido_por ON refresh_token(substituido_por);