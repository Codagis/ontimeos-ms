-- Script para criação do banco de dados ontimeos_dev no PostgreSQL
-- Execute este script como superusuário (postgres) antes de iniciar a aplicação em desenvolvimento

-- Conecte-se ao PostgreSQL como superusuário
-- psql -U postgres -h localhost

-- Criação do banco de dados de desenvolvimento
CREATE DATABASE ontimeos_dev
    WITH 
    OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'pt_BR.UTF-8'
    LC_CTYPE = 'pt_BR.UTF-8'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1
    IS_TEMPLATE = False;

-- Criação do usuário específico para a aplicação (se não existir)
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_catalog.pg_roles WHERE rolname = 'ontimeos_user') THEN
        CREATE USER ontimeos_user WITH
            LOGIN
            NOSUPERUSER
            NOCREATEDB
            NOCREATEROLE
            INHERIT
            NOREPLICATION
            CONNECTION LIMIT -1
            PASSWORD 'ontimeos_password';
    END IF;
END
$$;

-- Concessão de privilégios ao usuário
GRANT CONNECT ON DATABASE ontimeos_dev TO ontimeos_user;
GRANT USAGE ON SCHEMA public TO ontimeos_user;
GRANT CREATE ON SCHEMA public TO ontimeos_user;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO ontimeos_user;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO ontimeos_user;

-- Configurações específicas do banco de desenvolvimento
ALTER DATABASE ontimeos_dev SET timezone TO 'America/Sao_Paulo';
ALTER DATABASE ontimeos_dev SET lc_messages TO 'pt_BR.UTF-8';
ALTER DATABASE ontimeos_dev SET lc_monetary TO 'pt_BR.UTF-8';
ALTER DATABASE ontimeos_dev SET lc_numeric TO 'pt_BR.UTF-8';
ALTER DATABASE ontimeos_dev SET lc_time TO 'pt_BR.UTF-8';

-- Configurações específicas para desenvolvimento
ALTER DATABASE ontimeos_dev SET log_statement TO 'all';
ALTER DATABASE ontimeos_dev SET log_min_duration_statement TO 0;

-- Comentários
COMMENT ON DATABASE ontimeos_dev IS 'Banco de dados de desenvolvimento do sistema OntimeOS - Gestão de Ordens de Serviço';

-- Verificação
SELECT 
    datname as "Database Name",
    datowner as "Owner",
    encoding as "Encoding",
    datcollate as "Collate",
    datctype as "Ctype"
FROM pg_database 
WHERE datname IN ('ontimeos_dev', 'ontimeos');

-- Lista usuários criados
SELECT 
    usename as "Username",
    usesuper as "Superuser",
    usecreatedb as "Create DB",
    usecreaterole as "Create Role"
FROM pg_user 
WHERE usename = 'ontimeos_user';
