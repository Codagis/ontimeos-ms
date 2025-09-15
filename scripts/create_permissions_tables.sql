-- Script para criar as tabelas de permissões e perfis
-- Execute este script após a criação das tabelas básicas

-- Tabela de permissões
CREATE TABLE IF NOT EXISTS permissoes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    descricao VARCHAR(255) NOT NULL,
    chave VARCHAR(50) NOT NULL,
    categoria VARCHAR(100),
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    sistema BOOLEAN NOT NULL DEFAULT FALSE,
    empresa_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP NULL,
    
    UNIQUE KEY uk_permissao_chave (chave),
    INDEX idx_permissao_chave (chave),
    INDEX idx_permissao_deleted (deleted),
    FOREIGN KEY (empresa_id) REFERENCES empresas(id)
);

-- Tabela de perfis
CREATE TABLE IF NOT EXISTS perfis (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    descricao VARCHAR(255),
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    sistema BOOLEAN NOT NULL DEFAULT FALSE,
    empresa_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP NULL,
    
    UNIQUE KEY uk_perfil_nome_empresa (nome, empresa_id),
    INDEX idx_perfil_nome (nome),
    INDEX idx_perfil_deleted (deleted),
    FOREIGN KEY (empresa_id) REFERENCES empresas(id)
);

-- Tabela de relacionamento perfil-permissões
CREATE TABLE IF NOT EXISTS perfil_permissoes (
    perfil_id BIGINT NOT NULL,
    permissao_id BIGINT NOT NULL,
    
    PRIMARY KEY (perfil_id, permissao_id),
    INDEX idx_perfil_permissoes_perfil (perfil_id),
    INDEX idx_perfil_permissoes_permissao (permissao_id),
    FOREIGN KEY (perfil_id) REFERENCES perfis(id) ON DELETE CASCADE,
    FOREIGN KEY (permissao_id) REFERENCES permissoes(id) ON DELETE CASCADE
);

-- Atualizar tabela de usuários para usar perfil_id ao invés de perfil enum
-- Primeiro, adicionar a nova coluna
ALTER TABLE usuarios ADD COLUMN perfil_id BIGINT;

-- Adicionar coluna root
ALTER TABLE usuarios ADD COLUMN root BOOLEAN NOT NULL DEFAULT FALSE;

-- Criar índice para a nova coluna
CREATE INDEX idx_usuario_perfil_id ON usuarios(perfil_id);

-- Adicionar foreign key (comentado por enquanto para não quebrar dados existentes)
-- ALTER TABLE usuarios ADD FOREIGN KEY (perfil_id) REFERENCES perfis(id);

-- Comentário: Após migrar os dados existentes, remover a coluna 'perfil' antiga
-- ALTER TABLE usuarios DROP COLUMN perfil;
