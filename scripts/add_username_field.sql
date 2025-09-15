-- Script para adicionar o campo username na tabela usuarios
-- Execute este script no ambiente de desenvolvimento primeiro, depois em produção

-- Adicionar a coluna username
ALTER TABLE usuarios ADD COLUMN username VARCHAR(50);

-- Criar índice para o campo username
CREATE INDEX idx_usuario_username ON usuarios (username);

-- Atualizar registros existentes com username baseado no email (antes do @)
UPDATE usuarios 
SET username = SUBSTRING(email, 1, LOCATE('@', email) - 1)
WHERE username IS NULL OR username = '';

-- Se houver conflitos de username duplicados, adicionar sufixo numérico
SET @row_number = 0;
UPDATE usuarios u1
SET username = CONCAT(username, '_', (@row_number := @row_number + 1))
WHERE username IN (
    SELECT username FROM (
        SELECT username 
        FROM usuarios 
        WHERE username IS NOT NULL 
        GROUP BY username 
        HAVING COUNT(*) > 1
    ) AS duplicates
) AND u1.id NOT IN (
    SELECT id FROM (
        SELECT MIN(id) as id
        FROM usuarios 
        WHERE username IS NOT NULL
        GROUP BY username 
        HAVING COUNT(*) > 1
    ) AS keep_first
);

-- Tornar a coluna username obrigatória e única
ALTER TABLE usuarios MODIFY COLUMN username VARCHAR(50) NOT NULL;
ALTER TABLE usuarios ADD CONSTRAINT uk_usuario_username UNIQUE (username);

-- Comentário sobre a migração
-- Esta migração adiciona o campo username baseado na parte antes do @ do email
-- Se houver conflitos, números sequenciais são adicionados ao final
-- Exemplo: joao@empresa.com vira "joao", se já existir "joao" vira "joao_1"
