CREATE TABLE evento_autenticacao (
    id UUID PRIMARY KEY NOT NULL,
    usuario_id BIGINT,
    sessao_id UUID,
    tipo VARCHAR(60) NOT NULL,
    ip_origem VARCHAR(45),
    user_agent VARCHAR(512),
    criado_em TIMESTAMPTZ NOT NULL,

    CONSTRAINT fk_evento_autenticacao_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id),
    CONSTRAINT fk_evento_autenticacao_sessao_autenticacao FOREIGN KEY (sessao_id) REFERENCES sessao_autenticacao(id),
    CONSTRAINT chk_tipo CHECK (TRIM(tipo) <> '')
);

CREATE INDEX idx_evento_autenticacao_usuario_criado_em ON evento_autenticacao (usuario_id, criado_em DESC);

CREATE INDEX idx_evento_autenticacao_tipo_criado_em ON evento_autenticacao (tipo, criado_em DESC);