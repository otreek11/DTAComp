-- Schema inicial, espelhando as entidades JPA (com.dtacomp.api.schema.classes).
-- Enums gravados como texto (@Enumerated(EnumType.STRING)).

CREATE TABLE instituicao (
    id    uuid PRIMARY KEY,
    nome  varchar(255),
    sigla varchar(255)
);

CREATE TABLE usuario (
    id             uuid PRIMARY KEY,
    nome           varchar(255),
    email          varchar(255),
    senha_hash     varchar(255),
    perfil         varchar(32),
    id_instituicao uuid REFERENCES instituicao (id),
    id_externo     varchar(255)
);
CREATE INDEX idx_usuario_instituicao ON usuario (id_instituicao);

CREATE TABLE tag (
    id   uuid PRIMARY KEY,
    nome varchar(255)
);

CREATE TABLE conteudo (
    id         uuid PRIMARY KEY,
    titulo     varchar(255),
    resumo     text,
    tipo       varchar(32),
    status     varchar(32),
    data       date,
    id_externo varchar(255)
);
CREATE INDEX idx_conteudo_status ON conteudo (status);
CREATE INDEX idx_conteudo_tipo ON conteudo (tipo);

CREATE TABLE conteudo_tag (
    id_conteudo uuid NOT NULL REFERENCES conteudo (id),
    id_tag      uuid NOT NULL REFERENCES tag (id),
    PRIMARY KEY (id_conteudo, id_tag)
);

CREATE TABLE conteudo_texto (
    id_conteudo uuid PRIMARY KEY REFERENCES conteudo (id),
    corpo_html  text
);

CREATE TABLE conteudo_pdf (
    id_conteudo   uuid PRIMARY KEY REFERENCES conteudo (id),
    url_arquivo   varchar(255),
    tamanho_bytes real NOT NULL
);

CREATE TABLE imagem (
    id                uuid PRIMARY KEY,
    id_conteudo_texto uuid REFERENCES conteudo_texto (id_conteudo),
    url_image         varchar(255),
    legenda           varchar(255)
);
CREATE INDEX idx_imagem_conteudo_texto ON imagem (id_conteudo_texto);

CREATE TABLE revisao (
    id             uuid PRIMARY KEY,
    id_conteudo    uuid REFERENCES conteudo (id),
    id_revisor     uuid REFERENCES usuario (id),
    status         varchar(32),
    parecer_humano text,
    data_revisao   date
);
CREATE INDEX idx_revisao_conteudo ON revisao (id_conteudo);
CREATE INDEX idx_revisao_revisor ON revisao (id_revisor);

CREATE TABLE usuario_conteudo (
    id_usuario  uuid NOT NULL REFERENCES usuario (id),
    id_conteudo uuid NOT NULL REFERENCES conteudo (id),
    idx_posicao integer NOT NULL,
    PRIMARY KEY (id_conteudo, id_usuario)
);
