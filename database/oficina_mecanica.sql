DROP DATABASE IF EXISTS oficina_mecanica;
CREATE DATABASE oficina_mecanica
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE oficina_mecanica;

CREATE TABLE cliente (
    codigo INT AUTO_INCREMENT PRIMARY KEY,
    nome_completo VARCHAR(120) NOT NULL,
    cpf VARCHAR(14) NOT NULL UNIQUE,
    telefone VARCHAR(20) NOT NULL,
    email VARCHAR(120) NOT NULL,
    data_nascimento DATE NOT NULL
) ENGINE=InnoDB;

CREATE TABLE veiculo (
    codigo INT AUTO_INCREMENT PRIMARY KEY,
    codigo_cliente INT NOT NULL,
    placa VARCHAR(10) NOT NULL UNIQUE,
    marca VARCHAR(60) NOT NULL,
    modelo VARCHAR(80) NOT NULL,
    ano_fabricacao INT NOT NULL,
    cor VARCHAR(40) NOT NULL,
    quilometragem_atual INT NOT NULL CHECK (quilometragem_atual >= 0),
    CONSTRAINT fk_veiculo_cliente
        FOREIGN KEY (codigo_cliente) REFERENCES cliente(codigo)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE mecanico (
    codigo INT AUTO_INCREMENT PRIMARY KEY,
    nome_completo VARCHAR(120) NOT NULL,
    cpf VARCHAR(14) NOT NULL UNIQUE,
    telefone VARCHAR(20) NOT NULL,
    especialidade VARCHAR(80) NOT NULL,
    data_contratacao DATE NOT NULL,
    situacao ENUM('ATIVO', 'INATIVO') NOT NULL DEFAULT 'ATIVO'
) ENGINE=InnoDB;

CREATE TABLE servico (
    codigo INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    descricao TEXT NOT NULL,
    valor_mao_obra DECIMAL(10, 2) NOT NULL CHECK (valor_mao_obra > 0),
    tempo_estimado_minutos INT NOT NULL CHECK (tempo_estimado_minutos > 0),
    situacao ENUM('ATIVO', 'INATIVO') NOT NULL DEFAULT 'ATIVO'
) ENGINE=InnoDB;

CREATE TABLE peca (
    codigo INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    descricao TEXT NOT NULL,
    fabricante VARCHAR(80) NOT NULL,
    preco_unitario DECIMAL(10, 2) NOT NULL CHECK (preco_unitario >= 0),
    quantidade_disponivel INT NOT NULL CHECK (quantidade_disponivel >= 0),
    quantidade_reservada INT NOT NULL DEFAULT 0 CHECK (quantidade_reservada >= 0),
    CONSTRAINT chk_peca_estoque_comprometido
        CHECK (quantidade_disponivel >= quantidade_reservada)
) ENGINE=InnoDB;

CREATE TABLE ordem_servico (
    codigo INT AUTO_INCREMENT PRIMARY KEY,
    codigo_cliente INT NOT NULL,
    codigo_veiculo INT NOT NULL,
    data_entrada DATETIME NOT NULL,
    quilometragem_veiculo INT NOT NULL CHECK (quilometragem_veiculo >= 0),
    descricao_problema TEXT NOT NULL,
    diagnostico_inicial TEXT NULL,
    observacoes TEXT NULL,
    situacao ENUM('ABERTA', 'EM_EXECUCAO', 'AGUARDANDO_PECAS', 'CONCLUIDA', 'CANCELADA')
        NOT NULL DEFAULT 'ABERTA',
    data_inicio_execucao DATETIME NULL,
    data_conclusao DATETIME NULL,
    data_ultima_atualizacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    motivo_cancelamento TEXT NULL,
    valor_total_estimado DECIMAL(10, 2) NOT NULL DEFAULT 0.00 CHECK (valor_total_estimado >= 0),
    CONSTRAINT fk_os_cliente
        FOREIGN KEY (codigo_cliente) REFERENCES cliente(codigo)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT fk_os_veiculo
        FOREIGN KEY (codigo_veiculo) REFERENCES veiculo(codigo)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE os_servico (
    codigo INT AUTO_INCREMENT PRIMARY KEY,
    codigo_os INT NOT NULL,
    codigo_servico INT NOT NULL,
    valor_cobrado DECIMAL(10, 2) NOT NULL CHECK (valor_cobrado > 0),
    tempo_estimado_minutos INT NOT NULL CHECK (tempo_estimado_minutos > 0),
    CONSTRAINT fk_os_servico_os
        FOREIGN KEY (codigo_os) REFERENCES ordem_servico(codigo)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT fk_os_servico_servico
        FOREIGN KEY (codigo_servico) REFERENCES servico(codigo)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE os_peca (
    codigo INT AUTO_INCREMENT PRIMARY KEY,
    codigo_os INT NOT NULL,
    codigo_peca INT NOT NULL,
    quantidade INT NOT NULL CHECK (quantidade > 0),
    preco_unitario_cobrado DECIMAL(10, 2) NOT NULL CHECK (preco_unitario_cobrado >= 0),
    CONSTRAINT fk_os_peca_os
        FOREIGN KEY (codigo_os) REFERENCES ordem_servico(codigo)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT fk_os_peca_peca
        FOREIGN KEY (codigo_peca) REFERENCES peca(codigo)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE os_mecanico (
    codigo_os INT NOT NULL,
    codigo_mecanico INT NOT NULL,
    PRIMARY KEY (codigo_os, codigo_mecanico),
    CONSTRAINT fk_os_mecanico_os
        FOREIGN KEY (codigo_os) REFERENCES ordem_servico(codigo)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT fk_os_mecanico_mecanico
        FOREIGN KEY (codigo_mecanico) REFERENCES mecanico(codigo)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE os_historico_situacao (
    codigo INT AUTO_INCREMENT PRIMARY KEY,
    codigo_os INT NOT NULL,
    situacao_anterior ENUM('ABERTA', 'EM_EXECUCAO', 'AGUARDANDO_PECAS', 'CONCLUIDA', 'CANCELADA') NULL,
    situacao_nova ENUM('ABERTA', 'EM_EXECUCAO', 'AGUARDANDO_PECAS', 'CONCLUIDA', 'CANCELADA') NOT NULL,
    observacao TEXT NULL,
    data_hora_alteracao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_historico_os
        FOREIGN KEY (codigo_os) REFERENCES ordem_servico(codigo)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE pagamento (
    codigo INT AUTO_INCREMENT PRIMARY KEY,
    codigo_os INT NOT NULL,
    valor_pago DECIMAL(10, 2) NOT NULL CHECK (valor_pago > 0),
    data_pagamento DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    forma_pagamento ENUM('DINHEIRO', 'PIX', 'CARTAO_CREDITO', 'CARTAO_DEBITO') NOT NULL,
    CONSTRAINT fk_pagamento_os
        FOREIGN KEY (codigo_os) REFERENCES ordem_servico(codigo)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_veiculo_cliente ON veiculo(codigo_cliente);
CREATE INDEX idx_mecanico_especialidade ON mecanico(especialidade);
CREATE INDEX idx_os_situacao_data ON ordem_servico(situacao, data_entrada);
CREATE INDEX idx_pagamento_data ON pagamento(data_pagamento);
