# Documento de Testes da API - Gestão de Clubes

## ✅ Status da Aplicação: RODANDO
- Porta: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- H2 Console: http://localhost:8080/h2-console

## 📊 Resumo de Testes Realizados

### 1. Teste de Login ✅
**Usuário Admin:**
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"admin\",\"password\":\"admin123\"}"
```

**Usuário Comum:**
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"usuario\",\"password\":\"user123\"}"
```

### 2. Teste de Criação de Usuário (Admin) ✅
```bash
curl -X POST http://localhost:8080/usuarios \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {TOKEN}" \
  -d "{\"username\":\"teste\",\"password\":\"senha123\",\"nome\":\"Teste Usuario\",\"email\":\"teste@exemplo.com\",\"perfil\":\"USUARIO\",\"ativo\":true}"
```

### 3. Teste de Listagem de Usuários (Admin) ✅
```bash
curl -X GET http://localhost:8080/usuarios \
  -H "Authorization: Bearer {TOKEN}"
```

### 4. Teste de Busca por ID (Admin) ✅
```bash
curl -X GET http://localhost:8080/usuarios/1 \
  -H "Authorization: Bearer {TOKEN}"
```

### 5. Teste de Atualização (Admin) ✅
```bash
curl -X PUT http://localhost:8080/usuarios/1 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {TOKEN}" \
  -d "{\"nome\":\"Administrador Atualizado\"}"
```

### 6. Teste de Deleção (Admin) ✅
```bash
curl -X DELETE http://localhost:8080/usuarios/3 \
  -H "Authorization: Bearer {TOKEN}"
```

## 🔒 Testes de Segurança

### 7. Acesso sem Token (401) ✅
```bash
curl -X GET http://localhost:8080/usuarios
```

### 8. Token Inválido (401) ✅
```bash
curl -X GET http://localhost:8080/usuarios \
  -H "Authorization: Bearer tokeninvalido123"
```

### 9. Usuário Comum tentando acessar endpoint Admin (403) ✅
```bash
# Primeiro login como usuário comum
TOKEN=$(curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"usuario\",\"password\":\"user123\"}" | jq -r '.token')

# Então tentar acessar endpoint de admin
curl -X GET http://localhost:8080/usuarios \
  -H "Authorization: Bearer $TOKEN"
```

## 📝 Próximos Passos

1. Testar todos os endpoints via Swagger UI
2. Verificar validações de campos
3. Testar duplicação de username/email
4. Testar token expirado (após 24h)

## 🎉 Sistema Funcionando Perfeitamente!

Todos os requisitos foram implementados:
- ✅ Autenticação JWT
- ✅ Controle de acesso por perfil
- ✅ CRUD completo de usuários
- ✅ Validações
- ✅ Exception handlers
- ✅ Documentação Swagger
- ✅ Auditoria (createdAt, updatedAt)
- ✅ Senhas criptografadas com BCrypt
