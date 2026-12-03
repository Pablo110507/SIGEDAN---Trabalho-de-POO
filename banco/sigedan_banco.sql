-- =====================================================================
-- SIGEDAN - criação do banco de dados (MySQL 8)
-- Execute este script inteiro no MySQL Workbench.
-- =====================================================================

DROP DATABASE IF EXISTS sigedan;
CREATE DATABASE sigedan CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sigedan;

-- Estados: o id é o código do IBGE (ex.: 42 = Santa Catarina)
CREATE TABLE estado (
    id_estado  INT         NOT NULL,
    nome       VARCHAR(60) NOT NULL,
    sigla      CHAR(2)     NOT NULL,
    PRIMARY KEY (id_estado),
    UNIQUE KEY uk_estado_sigla (sigla)
) ENGINE=InnoDB;

-- Municípios: o id é o código do IBGE (ex.: 4214805 = Rio do Sul)
CREATE TABLE municipio (
    id_municipio INT          NOT NULL,
    nome         VARCHAR(100) NOT NULL,
    id_estado    INT          NOT NULL,
    regiao       VARCHAR(80)  NULL,
    latitude     DECIMAL(9,6) NULL,
    longitude    DECIMAL(9,6) NULL,
    PRIMARY KEY (id_municipio),
    KEY idx_municipio_regiao (regiao),
    KEY idx_municipio_nome (nome),
    CONSTRAINT fk_municipio_estado FOREIGN KEY (id_estado) REFERENCES estado (id_estado)
) ENGINE=InnoDB;

CREATE TABLE tipo_desastre (
    id_tipo    INT         NOT NULL AUTO_INCREMENT,
    nome       VARCHAR(60) NOT NULL,
    categoria  ENUM('HIDROLOGICO','GEOLOGICO','METEOROLOGICO','CLIMATOLOGICO') NOT NULL,
    PRIMARY KEY (id_tipo),
    UNIQUE KEY uk_tipo_nome (nome)
) ENGINE=InnoDB;

CREATE TABLE fonte_dados (
    id_fonte  INT          NOT NULL AUTO_INCREMENT,
    nome      VARCHAR(100) NOT NULL,
    url       VARCHAR(255) NULL,
    PRIMARY KEY (id_fonte),
    UNIQUE KEY uk_fonte_nome (nome)
) ENGINE=InnoDB;

CREATE TABLE ocorrencia (
    id_ocorrencia     INT           NOT NULL AUTO_INCREMENT,
    id_municipio      INT           NOT NULL,
    id_tipo           INT           NOT NULL,
    id_fonte          INT           NULL,
    data_ocorrencia   DATE          NOT NULL,
    gravidade         ENUM('BAIXA','MEDIA','ALTA','CRITICA') NOT NULL,
    mortos            INT           NOT NULL DEFAULT 0,
    feridos           INT           NOT NULL DEFAULT 0,
    desalojados       INT           NOT NULL DEFAULT 0,
    desabrigados      INT           NOT NULL DEFAULT 0,
    prejuizo_publico  DECIMAL(15,2) NOT NULL DEFAULT 0,
    prejuizo_privado  DECIMAL(15,2) NOT NULL DEFAULT 0,
    observacao        VARCHAR(255)  NULL,
    precipitacao_mm   DECIMAL(7,2)  NULL,   -- só para enchentes
    nivel_rio_m       DECIMAL(5,2)  NULL,   -- só para enchentes
    PRIMARY KEY (id_ocorrencia),
    KEY idx_ocorrencia_data (data_ocorrencia),
    KEY idx_ocorrencia_municipio (id_municipio),
    KEY idx_ocorrencia_tipo (id_tipo),
    CONSTRAINT fk_ocorrencia_municipio FOREIGN KEY (id_municipio) REFERENCES municipio (id_municipio),
    CONSTRAINT fk_ocorrencia_tipo      FOREIGN KEY (id_tipo)      REFERENCES tipo_desastre (id_tipo),
    CONSTRAINT fk_ocorrencia_fonte     FOREIGN KEY (id_fonte)     REFERENCES fonte_dados (id_fonte),
    CONSTRAINT ck_ocorrencia_pessoas   CHECK (mortos >= 0 AND feridos >= 0 AND desalojados >= 0 AND desabrigados >= 0),
    CONSTRAINT ck_ocorrencia_prejuizo  CHECK (prejuizo_publico >= 0 AND prejuizo_privado >= 0)
) ENGINE=InnoDB;

-- Medições diárias de chuva e nível de rio (uma por município por dia)
CREATE TABLE dado_climatico (
    id_dado          INT           NOT NULL AUTO_INCREMENT,
    id_municipio     INT           NOT NULL,
    data_medicao     DATE          NOT NULL,
    precipitacao_mm  DECIMAL(7,2)  NULL,
    nivel_rio_m      DECIMAL(5,2)  NULL,
    id_fonte         INT           NULL,
    PRIMARY KEY (id_dado),
    UNIQUE KEY uk_dado_municipio_data (id_municipio, data_medicao),
    CONSTRAINT fk_dado_municipio FOREIGN KEY (id_municipio) REFERENCES municipio (id_municipio),
    CONSTRAINT fk_dado_fonte     FOREIGN KEY (id_fonte)     REFERENCES fonte_dados (id_fonte)
) ENGINE=InnoDB;

-- Conferência: deve listar as 6 tabelas
SHOW TABLES;
