CREATE TABLE grupo_role (
    grupo_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,

    CONSTRAINT pk_grupo_role PRIMARY KEY (grupo_id, role_id),
    CONSTRAINT fk_grupo_role_grupo FOREIGN KEY (grupo_id) REFERENCES grupo(id),
    CONSTRAINT fk_grupo_role_role FOREIGN KEY (role_id) REFERENCES role(id)
);

CREATE INDEX idx_grupo_role_role_id ON grupo_role(role_id);