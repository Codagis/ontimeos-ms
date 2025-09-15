# Collections do Postman - OntimeOS API

Este diretório contém todas as collections do Postman para testar a API do sistema OntimeOS.

## 📁 Collections Disponíveis

### 1. **OntimeOS-API-Collection.json**
Collection principal com autenticação e health check
- Login/Logout
- Refresh Token
- Validação de Token
- Health Check

### 2. **Usuarios-Collection.json**
Gerenciamento de usuários
- CRUD completo de usuários
- Atualização de senhas
- Relatório de desempenho dos técnicos

### 3. **Clientes-Collection.json**
Gerenciamento de clientes
- CRUD completo de clientes
- Busca por CPF/CNPJ, email, tipo
- Ativação/Inativação
- Exportação para Excel

### 4. **Empresas-Collection.json**
Gerenciamento de empresas (sistema whitelabel)
- CRUD completo de empresas
- Busca por CNPJ, email
- Aplicação de temas
- Listagem com paginação

### 5. **Ordens-Servico-Collection.json**
Gerenciamento de ordens de serviço
- CRUD completo de OS
- Controle de status
- Geração de PDF
- Próximo número da OS

### 6. **Equipamentos-Collection.json**
Gerenciamento de equipamentos
- CRUD completo de equipamentos
- Busca por tipo, cliente
- Contagem por cliente

### 7. **Orcamentos-Collection.json**
Gerenciamento de orçamentos
- CRUD completo de orçamentos
- Geração de PDF
- Filtros por status e cliente

### 8. **Perfis-Collection.json**
Gerenciamento de perfis
- CRUD completo de perfis
- Busca paginada
- Controle de permissões

### 9. **Permissoes-Collection.json**
Gerenciamento de permissões
- CRUD completo de permissões
- Busca por categoria
- Controle de acesso

### 10. **Pecas-Materiais-Collection.json**
Gerenciamento de peças e materiais
- CRUD completo de peças/materiais
- Controle de estoque

### 11. **Tipos-Servico-Collection.json**
Gerenciamento de tipos de serviço
- CRUD completo de tipos de serviço
- Categorização
- Ativação/Inativação

### 12. **Itens-Orcamento-Collection.json**
Gerenciamento de itens de orçamento
- CRUD de itens dentro de orçamentos
- Cálculo de valores

### 13. **Itens-OS-Utilizados-Collection.json**
Controle de peças utilizadas em OS
- Registro de peças utilizadas
- Controle de quantidades

### 14. **Registros-Tempo-Collection.json**
Controle de tempo trabalhado
- Início/fim de registros de tempo
- Controle de horas trabalhadas

### 15. **Registros-Deslocamento-Collection.json**
Controle de deslocamentos
- Registro de quilometragem
- Controle de custos de viagem

### 16. **Fotos-OS-Collection.json**
Gerenciamento de fotos das OS
- Upload de fotos
- Organização por tipo

### 17. **Assinaturas-OS-Collection.json**
Gerenciamento de assinaturas digitais
- Assinatura de clientes e técnicos
- Validação de serviços

### 18. **Imagens-Temporarias-Collection.json**
Acesso a imagens temporárias
- Recuperação de arquivos temporários

## 🚀 Como Usar

### 1. Importar Collections
1. Abra o Postman
2. Clique em "Import"
3. Selecione os arquivos JSON das collections
4. Importe todas as collections

### 2. Configurar Variáveis de Ambiente
Crie um ambiente no Postman com as seguintes variáveis:

```json
{
  "base_url": "http://localhost:8080",
  "access_token": "",
  "refresh_token": "",
  "usuario_id": "1",
  "cliente_id": "1",
  "empresa_id": "1",
  "os_id": "1",
  "orcamento_id": "1",
  "equipamento_id": "1",
  "perfil_id": "1",
  "permissao_id": "1",
  "peca_id": "1",
  "tipo_servico_id": "1",
  "item_id": "1",
  "registro_id": "1",
  "foto_id": "1"
}
```

### 3. Fluxo de Autenticação
1. **Login**: Use o endpoint de login para obter os tokens
2. **Configurar Token**: Copie o `access_token` da resposta para a variável de ambiente
3. **Usar APIs**: Todas as outras requisições usarão automaticamente o token

### 4. Exemplo de Login
```json
POST {{base_url}}/api/auth/login
{
  "username": "admin",
  "password": "admin123"
}
```

### 5. Configuração Automática de Token
Adicione este script no "Tests" do endpoint de login:

```javascript
if (pm.response.code === 200) {
    const response = pm.response.json();
    pm.environment.set("access_token", response.accessToken);
    pm.environment.set("refresh_token", response.refreshToken);
}
```

## 🔧 Configurações Importantes

### Headers Padrão
Todas as requisições autenticadas incluem:
```
Authorization: Bearer {{access_token}}
Content-Type: application/json
```

### Códigos de Status Esperados
- **200**: Sucesso
- **201**: Criado com sucesso
- **204**: Excluído com sucesso
- **400**: Dados inválidos
- **401**: Não autorizado
- **403**: Acesso negado
- **404**: Não encontrado
- **500**: Erro interno do servidor

## 📝 Notas Importantes

1. **Autenticação**: A maioria dos endpoints requer autenticação via Bearer Token
2. **Permissões**: Alguns endpoints têm controle de permissões específicas
3. **Paginação**: Endpoints de listagem suportam paginação
4. **Filtros**: Muitos endpoints suportam filtros por parâmetros de query
5. **PDFs**: Endpoints de geração de PDF retornam arquivos binários
6. **Uploads**: Endpoints de upload de arquivos requerem multipart/form-data

## 🐛 Troubleshooting

### Token Expirado
Se receber erro 401, use o endpoint de refresh token:
```json
POST {{base_url}}/api/auth/refresh
{
  "refreshToken": "{{refresh_token}}"
}
```

### Erro de Permissão
Verifique se o usuário tem as permissões necessárias para a operação.

### Problemas de CORS
Certifique-se de que o servidor está configurado para aceitar requisições do Postman.

## 📞 Suporte

Para dúvidas ou problemas com as collections, consulte a documentação da API ou entre em contato com a equipe de desenvolvimento.
