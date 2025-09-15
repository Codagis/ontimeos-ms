-- Script de migração para converter perfis antigos para o novo sistema
-- Execute este script APÓS criar as permissões e perfis padrão

-- Primeiro, vamos criar perfis temporários baseados nos perfis antigos
-- Isso deve ser executado após a inicialização do sistema

-- Inserir permissões padrão para cada empresa (se não existirem)
-- Este script assume que as permissões já foram criadas pelo SistemaInicializacaoService

-- Atualizar usuários que tinham perfil ADMIN para usar o perfil Padrão e marcar como root
UPDATE usuarios u 
JOIN perfis p ON p.nome = 'Padrão' AND p.empresa_id = u.empresa_id
SET u.perfil_id = p.id, u.root = TRUE
WHERE u.perfil = 'ADMIN' AND u.deleted = FALSE;

-- Atualizar usuários que tinham perfil TECNICO para usar o perfil Padrão
UPDATE usuarios u 
JOIN perfis p ON p.nome = 'Padrão' AND p.empresa_id = u.empresa_id
SET u.perfil_id = p.id 
WHERE u.perfil = 'TECNICO' AND u.deleted = FALSE;

-- Verificar se todos os usuários foram migrados
SELECT 
    u.id,
    u.nome,
    u.email,
    u.perfil as perfil_antigo,
    p.nome as perfil_novo,
    CASE 
        WHEN u.perfil_id IS NULL THEN 'NÃO MIGRADO'
        ELSE 'MIGRADO'
    END as status_migracao
FROM usuarios u
LEFT JOIN perfis p ON p.id = u.perfil_id
WHERE u.deleted = FALSE
ORDER BY u.id;

-- Após confirmar que todos os usuários foram migrados com sucesso,
-- você pode remover a coluna perfil antiga:
-- ALTER TABLE usuarios DROP COLUMN perfil;
