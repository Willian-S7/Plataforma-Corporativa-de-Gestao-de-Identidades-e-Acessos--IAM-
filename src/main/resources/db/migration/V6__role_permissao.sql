CREATE TABLE role_permissao (
    role_id BIGINT NOT NULL,
    permissao VARCHAR(100) NOT NULL,

    PRIMARY KEY (role_id, permissao),

    CONSTRAINT fk_role_permissao_role FOREIGN KEY (role_id) REFERENCES role(id),

    CONSTRAINT chk_permissao_formato CHECK (permissao ~ '^[A-Z0-9_]+$')
);