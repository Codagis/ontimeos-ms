# Configuração de Perfis - OntimeOS

Este projeto utiliza perfis do Spring Boot para diferentes ambientes. O banco de dados principal é **ontimeos**.

## Perfis Disponíveis

### 1. Desenvolvimento (`dev`)
- **Arquivo**: `application-dev.properties`
- **Banco**: H2 em memória (nome: `ontimeos`)
- **Características**:
  - Console H2 habilitado em `/h2-console`
  - Logs detalhados (DEBUG)
  - DDL desabilitado (none)
  - CORS permissivo
  - JWT com chave de desenvolvimento

### 2. Produção (`prod`)
- **Arquivo**: `application-prod.properties`
- **Banco**: PostgreSQL (nome: `ontimeos`)
- **Características**:
  - Logs otimizados (INFO/WARN)
  - DDL em modo validate
  - Pool de conexões configurado
  - CORS restritivo
  - JWT com variáveis de ambiente
  - Cache com Caffeine
  - Compressão habilitada

## Como Usar

### Executar em Desenvolvimento
```bash
# Usando Maven
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Ou definindo variável de ambiente
export SPRING_PROFILES_ACTIVE=dev
mvn spring-boot:run
```

### Executar em Produção
```bash
# Usando Maven
mvn spring-boot:run -Dspring-boot.run.profiles=prod

# Ou definindo variável de ambiente
export SPRING_PROFILES_ACTIVE=prod
mvn spring-boot:run
```

### Variáveis de Ambiente para Produção

Configure as seguintes variáveis de ambiente em produção:

```bash
# Banco de dados
export DB_USERNAME=ontimeos_user
export DB_PASSWORD=sua_senha_segura

# JWT
export JWT_SECRET=sua_chave_jwt_muito_segura_e_longa
export JWT_EXPIRATION=86400000
export JWT_REFRESH_EXPIRATION=604800000

# Servidor
export SERVER_PORT=8080

# CORS
export CORS_ALLOWED_ORIGINS=https://seudominio.com
```

## Estrutura dos Arquivos

```
src/main/resources/
├── application.properties          # Configurações base
├── application-dev.properties      # Desenvolvimento
├── application-prod.properties     # Produção
└── README-PROFILES.md             # Esta documentação
```

## Banco de Dados

- **Nome**: `ontimeos`
- **Desenvolvimento**: H2 em memória
- **Produção**: PostgreSQL

### Scripts SQL Disponíveis
- `script_empresa_basico.sql`
- `script_empresa_escape.sql`
- `script_empresa_final.sql`
- `script_empresa_simples.sql`
- `script_insercao_empresa.sql`
- `script_insercao_empresa_corrigido.sql`

## Segurança

### Desenvolvimento
- JWT com chave fixa (apenas para desenvolvimento)
- CORS permissivo
- Logs detalhados

### Produção
- JWT com chave via variável de ambiente
- CORS restritivo
- Logs otimizados
- SSL configurável (descomente as linhas no arquivo prod)
