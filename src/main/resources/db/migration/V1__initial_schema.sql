CREATE TABLE condominios (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    cnpj VARCHAR(14) NOT NULL,
    CONSTRAINT uk_condominios_cnpj UNIQUE (cnpj)
) ENGINE=InnoDB;

CREATE TABLE categorias (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(80) NOT NULL,
    descricao VARCHAR(255),
    CONSTRAINT uk_categorias_nome UNIQUE (nome)
) ENGINE=InnoDB;

CREATE TABLE unidades (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    condominio_id BIGINT NOT NULL,
    bloco VARCHAR(30) NOT NULL,
    numero VARCHAR(20) NOT NULL,
    CONSTRAINT uk_unidade_local UNIQUE (condominio_id, bloco, numero),
    CONSTRAINT fk_unidade_condominio FOREIGN KEY (condominio_id)
        REFERENCES condominios (id)
) ENGINE=InnoDB;

CREATE TABLE usuarios (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    condominio_id BIGINT NOT NULL,
    unidade_id BIGINT,
    nome VARCHAR(120) NOT NULL,
    email VARCHAR(180) NOT NULL,
    perfil VARCHAR(20) NOT NULL,
    CONSTRAINT uk_usuarios_email UNIQUE (email),
    CONSTRAINT fk_usuario_condominio FOREIGN KEY (condominio_id)
        REFERENCES condominios (id),
    CONSTRAINT fk_usuario_unidade FOREIGN KEY (unidade_id)
        REFERENCES unidades (id)
) ENGINE=InnoDB;

CREATE TABLE chamados (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    condominio_id BIGINT NOT NULL,
    categoria_id BIGINT NOT NULL,
    autor_id BIGINT NOT NULL,
    responsavel_id BIGINT,
    unidade_id BIGINT,
    titulo VARCHAR(150) NOT NULL,
    descricao VARCHAR(2000) NOT NULL,
    local_texto VARCHAR(180) NOT NULL,
    prioridade_sugerida VARCHAR(12) NOT NULL,
    prioridade VARCHAR(12) NOT NULL,
    status VARCHAR(20) NOT NULL,
    visibilidade VARCHAR(10) NOT NULL,
    data_abertura DATETIME(6) NOT NULL,
    data_conclusao DATETIME(6),
    CONSTRAINT fk_chamado_condominio FOREIGN KEY (condominio_id)
        REFERENCES condominios (id),
    CONSTRAINT fk_chamado_categoria FOREIGN KEY (categoria_id)
        REFERENCES categorias (id),
    CONSTRAINT fk_chamado_autor FOREIGN KEY (autor_id)
        REFERENCES usuarios (id),
    CONSTRAINT fk_chamado_responsavel FOREIGN KEY (responsavel_id)
        REFERENCES usuarios (id),
    CONSTRAINT fk_chamado_unidade FOREIGN KEY (unidade_id)
        REFERENCES unidades (id),
    INDEX ix_chamados_condominio_status (condominio_id, status),
    INDEX ix_chamados_data_abertura (data_abertura)
) ENGINE=InnoDB;
