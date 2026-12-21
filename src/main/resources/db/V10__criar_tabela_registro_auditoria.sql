CREATE TABLE registro_auditoria (
    id UUID PRIMARY KEY NOT NULL,
    usuario_responsavel_id BIGINT,
    recurso VARCHAR(60) NOT NULL,
    recurso_id VARCHAR(100) NOT NULL,
    acao VARCHAR(60) NOT NULL,
    dados_anteriores JSONB,
    dados_novos JSONB,
    ip_origem VARCHAR(45),
    criado_em TIMESTAMPTZ NOT NULL,

    CONSTRAINT fk_registro_auditoria_usuario FOREIGN KEY (usuario_responsavel_id) REFERENCES usuario(id)
);

CREATE INDEX idx_auditoria_responsavel_data ON registro_auditoria (usuario_responsavel_id, criado_em DESC);

CREATE INDEX idx_auditoria_recurso_data ON registro_auditoria (recurso, recurso_id, criado_em DESC);