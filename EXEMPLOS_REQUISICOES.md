# Exemplos de Requisições - Postman Collection

## Collection: Gestão de Clubes API

### 📂 1. Autenticação

#### 1.1 Login - Admin
```
POST http://localhost:8080/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

#### 1.2 Login - Usuário
```
POST http://localhost:8080/auth/login
Content-Type: application/json

{
  "username": "usuario",
  "password": "user123"
}
```

#### 1.3 Login - Credenciais Inválidas (Teste de Erro)
```
POST http://localhost:8080/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "senhaerrada"
}
```

---

### 📂 2. Usuários (Requer token de ADMINISTRADOR)

> **Importante:** Adicione o header em todas as requisições:
> ```
> Authorization: Bearer {SEU_TOKEN_AQUI}
> ```

#### 2.1 Criar Usuário
```
POST http://localhost:8080/usuarios
Authorization: Bearer {TOKEN}
Content-Type: application/json

{
  "username": "joaosilva",
  "password": "senha123456",
  "nome": "João da Silva",
  "email": "joao.silva@exemplo.com",
  "perfil": "USUARIO",
  "ativo": true
}
```

#### 2.2 Criar Administrador
```
POST http://localhost:8080/usuarios
Authorization: Bearer {TOKEN}
Content-Type: application/json

{
  "username": "admin2",
  "password": "admin456",
  "nome": "Segundo Administrador",
  "email": "admin2@gestaoclubes.com",
  "perfil": "ADMINISTRADOR",
  "ativo": true
}
```

#### 2.3 Criar Usuário - Teste de Validação (Erro)
```
POST http://localhost:8080/usuarios
Authorization: Bearer {TOKEN}
Content-Type: application/json

{
  "username": "ab",
  "password": "123",
  "nome": "",
  "email": "emailinvalido",
  "perfil": "USUARIO"
}
```

#### 2.4 Listar Todos os Usuários
```
GET http://localhost:8080/usuarios
Authorization: Bearer {TOKEN}
```

#### 2.5 Buscar Usuário por ID
```
GET http://localhost:8080/usuarios/1
Authorization: Bearer {TOKEN}
```

#### 2.6 Buscar Usuário Inexistente (Teste de Erro)
```
GET http://localhost:8080/usuarios/999
Authorization: Bearer {TOKEN}
```

#### 2.7 Atualizar Usuário - Atualizar Nome e Email
```
PUT http://localhost:8080/usuarios/2
Authorization: Bearer {TOKEN}
Content-Type: application/json

{
  "nome": "Usuário Comum Atualizado",
  "email": "novoemail@gestaoclubes.com"
}
```

#### 2.8 Atualizar Usuário - Mudar Perfil
```
PUT http://localhost:8080/usuarios/2
Authorization: Bearer {TOKEN}
Content-Type: application/json

{
  "perfil": "ADMINISTRADOR"
}
```

#### 2.9 Atualizar Usuário - Desativar
```
PUT http://localhost:8080/usuarios/2
Authorization: Bearer {TOKEN}
Content-Type: application/json

{
  "ativo": false
}
```

#### 2.10 Atualizar Usuário - Mudar Senha
```
PUT http://localhost:8080/usuarios/2
Authorization: Bearer {TOKEN}
Content-Type: application/json

{
  "password": "novasenha123"
}
```

#### 2.11 Deletar Usuário
```
DELETE http://localhost:8080/usuarios/3
Authorization: Bearer {TOKEN}
```

---

### 📂 3. Testes de Segurança

#### 3.1 Acesso sem Token (Deve retornar 401)
```
GET http://localhost:8080/usuarios
```

#### 3.2 Acesso com Token Inválido (Deve retornar 401)
```
GET http://localhost:8080/usuarios
Authorization: Bearer tokeninvalido123
```

#### 3.3 Acesso com Token de Usuário Comum (Deve retornar 403)
```
# Primeiro faça login como "usuario"
POST http://localhost:8080/auth/login
Content-Type: application/json

{
  "username": "usuario",
  "password": "user123"
}

# Depois tente acessar endpoint de admin com esse token
GET http://localhost:8080/usuarios
Authorization: Bearer {TOKEN_DO_USUARIO}
```

---

## 💡 Dicas para Testes no Postman

### 1. Variáveis de Ambiente
Crie uma environment com:
```
baseUrl: http://localhost:8080
token: (deixe vazio inicialmente)
```

### 2. Script para Salvar Token Automaticamente
No endpoint de login, adicione em "Tests":
```javascript
if (pm.response.code === 200) {
    var jsonData = pm.response.json();
    pm.environment.set("token", jsonData.token);
    console.log("Token salvo:", jsonData.token);
}
```

### 3. Usar Variáveis nas Requisições
```
POST {{baseUrl}}/auth/login
Authorization: Bearer {{token}}
```

---

## 🧪 Cenários de Teste

### Cenário 1: Fluxo Completo Admin
1. Login como admin
2. Criar novo usuário
3. Listar todos
4. Buscar usuário específico
5. Atualizar usuário
6. Deletar usuário

### Cenário 2: Validações
1. Tentar criar usuário com username duplicado
2. Tentar criar usuário com email duplicado
3. Tentar criar usuário com dados inválidos
4. Tentar buscar usuário inexistente

### Cenário 3: Segurança
1. Tentar acessar endpoint sem token
2. Tentar acessar com token inválido
3. Tentar acessar com token de usuário comum
4. Verificar expiração do token (após 24h)

---

## 📋 Checklist de Testes

- [ ] Login com credenciais válidas
- [ ] Login com credenciais inválidas
- [ ] Criar usuário com dados válidos
- [ ] Criar usuário com username duplicado
- [ ] Criar usuário com email duplicado
- [ ] Criar usuário com validações inválidas
- [ ] Listar todos os usuários
- [ ] Buscar usuário por ID existente
- [ ] Buscar usuário por ID inexistente
- [ ] Atualizar dados do usuário
- [ ] Atualizar senha do usuário
- [ ] Deletar usuário existente
- [ ] Deletar usuário inexistente
- [ ] Acesso sem token (401)
- [ ] Acesso com token inválido (401)
- [ ] Acesso de usuário comum a endpoint admin (403)

---

## 🔍 Respostas Esperadas

### Login Sucesso (200)
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "expiresIn": 86400000,
  "username": "admin",
  "perfil": "ADMINISTRADOR"
}
```

### Usuário Criado (201)
```json
{
  "id": 3,
  "username": "joaosilva",
  "nome": "João da Silva",
  "email": "joao.silva@exemplo.com",
  "perfil": "USUARIO",
  "ativo": true,
  "createdAt": "2026-02-26T10:30:00",
  "updatedAt": "2026-02-26T10:30:00"
}
```

### Erro de Validação (400)
```json
{
  "timestamp": "2026-02-26T10:30:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Erro de validação nos campos enviados",
  "path": "/usuarios",
  "validationErrors": {
    "username": "Username deve ter entre 3 e 50 caracteres",
    "password": "Password deve ter no mínimo 6 caracteres",
    "email": "Email deve ser válido"
  }
}
```

### Não Autorizado (401)
```json
{
  "timestamp": "2026-02-26T10:30:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Token JWT inválido",
  "path": "/usuarios"
}
```

### Proibido (403)
```json
{
  "timestamp": "2026-02-26T10:30:00",
  "status": 403,
  "error": "Forbidden",
  "message": "Acesso negado",
  "path": "/usuarios"
}
```

### Não Encontrado (404)
```json
{
  "timestamp": "2026-02-26T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Usuário não encontrado com ID: 999",
  "path": "/usuarios/999"
}
```

### Conflito (409)
```json
{
  "timestamp": "2026-02-26T10:30:00",
  "status": 409,
  "error": "Conflict",
  "message": "Username já está em uso: joaosilva",
  "path": "/usuarios"
}
```
