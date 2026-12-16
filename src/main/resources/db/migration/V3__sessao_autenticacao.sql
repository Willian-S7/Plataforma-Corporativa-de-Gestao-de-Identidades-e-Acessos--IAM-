CREATE TABLE sessao_autenticacao (
    id UUID PRIMARY KEY, 
    usuario_id BIGINT NOT NULL,
    criada_em TIMESTAMPTZ NOT NULL,
    ultimo_uso_em TIMESTAMPTZ NOT NULL,
    expira_em TIMESTAMPTZ NOT NULL,
    revogada_em TIMESTAMPTZ,

CONSTRAINT fk_sessao_autenticacao_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id),
CONSTRAINT chk_expira_em CHECK (expira_em > criada_em),
CONSTRAINT chk_ultimo_uso_pos_criacao CHECK (ultimo_uso_em >= criada_em),
CONSTRAINT chk_ultimo_uso_antes_expiracao CHECK (ultimo_uso_em < expira_em),
CONSTRAINT chk_revogacao CHECK (revogada_em IS NULL OR revogada_em >= ultimo_uso_em)
);

CREATE INDEX idx_sessao_usuario_id ON sessao_autenticacao(usuario_id);