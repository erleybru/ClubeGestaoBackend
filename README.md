# 🔐 Sistema de Autenticação JWT - Spring Boot

Sistema completo de autenticação e gerenciamento de usuários desenvolvido com **Spring Boot 4**, **Spring Security 6** e **JWT**.

## 📋 Características

### Segurança
✅ Autenticação JWT (JSON Web Token)  
✅ Senhas criptografadas com BCrypt  
✅ Controle de acesso baseado em perfis (RBAC)  
✅ API Stateless (sem sessão)  
✅ Filtro JWT personalizado  
✅ Tratamento de tokens expirados  
✅ Validação de campos com Bean Validation  

### Arquitetura
✅ Arquitetura em camadas (Controller → Service → Repository)  
✅ DTOs para entrada e saída de dados  
✅ Exception Handler global  
✅ Auditoria automática (createdAt, updatedAt)  
✅ Documentação OpenAPI/Swagger  

## 🏗 Arquitetura do Projeto

```
src/main/java/br/eti/erley/gestaoclubes/
├── config/             # Configurações (Security, OpenAPI, DataInitializer)
├── controller/         # Controladores REST
├── dto/               # Data Transfer Objects
├── entity/            # Entidades JPA
├── exception/         # Exceções customizadas e handlers
├── repository/        # Repositórios JPA
├── security/          # Classes de segurança (JWT, Filtros)
└── service/           # Lógica de negócio
```

## 🛠 Tecnologias Utilizadas

- **Java 25**
- **Spring Boot 4.0.3**
- **Spring Security 6**
- **Spring Data JPA**
- **JWT (jjwt 0.12.5)**
- **H2 Database** (desenvolvimento)
- **Lombok**
- **Bean Validation**
- **SpringDoc OpenAPI 3**

## 🚀 Como Executar

### Pré-requisitos
- JDK 17 ou superior
- Maven 3.6+

### Passos

1. **Clone o repositório**
```bash
git clone <url-do-repositorio>
cd gestaoclubes
```

2. **Compile o projeto**
```bash
mvn clean install
```

3. **Execute a aplicação**
```bash
mvn spring-boot:run
```

4. **Acesse a aplicação**
- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- H2 Console: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:gestaoclubes`
  - Username: `sa`
  - Password: *(deixe em branco)*

## 👥 Usuários Padrão

O sistema cria automaticamente dois usuários para teste:

| Username | Password  | Perfil         | Email                      |
|----------|-----------|----------------|----------------------------|
| admin    | admin123  | ADMINISTRADOR  | admin@gestaoclubes.com     |
| usuario  | user123   | USUARIO        | usuario@gestaoclubes.com   |

## 📡 Endpoints da API

### 🔓 Autenticação (Público)

#### POST /auth/login
Realiza login e retorna token JWT.

**Request:**
```json
{
  "username": "admin",
  "password": "admin123"
}
```

**Response (200):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "expiresIn": 86400000,
  "username": "admin",
  "perfil": "ADMINISTRADOR"
}
```

### 🔒 Gerenciamento de Usuários (Apenas ADMINISTRADOR)

> **Nota:** Todos os endpoints abaixo requerem autenticação JWT com perfil ADMINISTRADOR.
> 
> Adicione o header: `Authorization: Bearer {token}`

#### POST /usuarios
Cria um novo usuário.

**Request:**
```json
{
  "username": "novouser",
  "password": "senha123",
  "nome": "Nome Completo",
  "email": "email@exemplo.com",
  "perfil": "USUARIO",
  "ativo": true
}
```

**Response (201):**
```json
{
  "id": 3,
  "username": "novouser",
  "nome": "Nome Completo",
  "email": "email@exemplo.com",
  "perfil": "USUARIO",
  "ativo": true,
  "createdAt": "2026-02-26T10:30:00",
  "updatedAt": "2026-02-26T10:30:00"
}
```

#### GET /usuarios
Lista todos os usuários.

**Response (200):**
```json
[
  {
    "id": 1,
    "username": "admin",
    "nome": "Administrador do Sistema",
    "email": "admin@gestaoclubes.com",
    "perfil": "ADMINISTRADOR",
    "ativo": true,
    "createdAt": "2026-02-26T09:00:00",
    "updatedAt": "2026-02-26T09:00:00"
  }
]
```

#### GET /usuarios/{id}
Busca usuário por ID.

**Response (200):**
```json
{
  "id": 1,
  "username": "admin",
  "nome": "Administrador do Sistema",
  "email": "admin@gestaoclubes.com",
  "perfil": "ADMINISTRADOR",
  "ativo": true,
  "createdAt": "2026-02-26T09:00:00",
  "updatedAt": "2026-02-26T09:00:00"
}
```

#### PUT /usuarios/{id}
Atualiza dados do usuário (campos opcionais).

**Request:**
```json
{
  "nome": "Novo Nome",
  "email": "novoemail@exemplo.com",
  "perfil": "ADMINISTRADOR",
  "ativo": false
}
```

**Response (200):**
```json
{
  "id": 1,
  "username": "admin",
  "nome": "Novo Nome",
  "email": "novoemail@exemplo.com",
  "perfil": "ADMINISTRADOR",
  "ativo": false,
  "createdAt": "2026-02-26T09:00:00",
  "updatedAt": "2026-02-26T11:30:00"
}
```

#### DELETE /usuarios/{id}
Remove um usuário.

**Response (204 No Content)**

## 🧪 Exemplos de Requisições curl

### 1. Login
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

### 2. Criar Usuário
```bash
curl -X POST http://localhost:8080/usuarios \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {SEU_TOKEN}" \
  -d '{
    "username": "teste",
    "password": "senha123",
    "nome": "Usuário Teste",
    "email": "teste@exemplo.com",
    "perfil": "USUARIO",
    "ativo": true
  }'
```

### 3. Listar Usuários
```bash
curl -X GET http://localhost:8080/usuarios \
  -H "Authorization: Bearer {SEU_TOKEN}"
```

### 4. Buscar Usuário por ID
```bash
curl -X GET http://localhost:8080/usuarios/1 \
  -H "Authorization: Bearer {SEU_TOKEN}"
```

### 5. Atualizar Usuário
```bash
curl -X PUT http://localhost:8080/usuarios/1 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {SEU_TOKEN}" \
  -d '{
    "nome": "Nome Atualizado",
    "ativo": true
  }'
```

### 6. Deletar Usuário
```bash
curl -X DELETE http://localhost:8080/usuarios/3 \
  -H "Authorization: Bearer {SEU_TOKEN}"
```

## 🔒 Configurações de Segurança

### JWT
- **Secret Key:** Configurada em `application.yml`
- **Tempo de Expiração:** 24 horas (86400000 ms)
- **Algoritmo:** HS256
- **Formato:** Bearer Token

### Endpoints Públicos
- `/auth/**` - Autenticação
- `/h2-console/**` - Console H2
- `/swagger-ui/**` - Documentação Swagger
- `/v3/api-docs/**` - especificação OpenAPI
- `/error` - Tratamento de erros

### Endpoints Protegidos
Todos os endpoints `/usuarios/**` exigem:
- ✅ Autenticação JWT válida
- ✅ Perfil ADMINISTRADOR

## 📊 Estrutura do Banco de Dados

### Tabela: usuarios

| Coluna     | Tipo          | Constraints              |
|------------|---------------|--------------------------|
| id         | BIGINT        | PK, AUTO_INCREMENT       |
| username   | VARCHAR(50)   | NOT NULL, UNIQUE         |
| password   | VARCHAR(255)  | NOT NULL                 |
| nome       | VARCHAR(100)  | NOT NULL                 |
| email      | VARCHAR(100)  | NOT NULL, UNIQUE         |
| perfil     | VARCHAR(20)   | NOT NULL                 |
| ativo      | BOOLEAN       | NOT NULL, DEFAULT TRUE   |
| created_at | TIMESTAMP     | NOT NULL                 |
| updated_at | TIMESTAMP     | NOT NULL                 |

## 🛡 Boas Práticas Implementadas

### Segurança
- ✅ Senhas nunca retornadas nas respostas
- ✅ BCrypt para hash de senha (strength 10)
- ✅ JWT assinado com chave segura
- ✅ Validação de token expirado
- ✅ CSRF desabilitado (API stateless)
- ✅ CORS configurado
- ✅ Session Policy: STATELESS

### Código
- ✅ Separação em camadas
- ✅ DTOs para entrada/saída
- ✅ Validação com Bean Validation
- ✅ Exception Handler global
- ✅ Logging estruturado
- ✅ Uso de Lombok
- ✅ Auditoria automática

## ⚠️ Tratamento de Erros

O sistema retorna erros estruturados:

```json
{
  "timestamp": "2026-02-26T10:30:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Credenciais inválidas",
  "path": "/auth/login"
}
```

### Códigos de Status

| Código | Descrição                      |
|--------|--------------------------------|
| 200    | Sucesso                        |
| 201    | Criado com sucesso             |
| 204    | Sem conteúdo (delete)          |
| 400    | Validação falhou               |
| 401    | Não autenticado / Token inválido |
| 403    | Sem permissão                  |
| 404    | Recurso não encontrado         |
| 409    | Conflito (duplicação)          |
| 500    | Erro interno                   |

## 📝 Validações Implementadas

### LoginRequestDTO
- username: obrigatório
- password: obrigatório

### UsuarioRequestDTO
- username: obrigatório, 3-50 caracteres
- password: obrigatório, mínimo 6 caracteres
- nome: obrigatório, máximo 100 caracteres
- email: obrigatório, formato válido, máximo 100 caracteres
- perfil: obrigatório
- ativo: opcional

### UsuarioUpdateDTO (todos opcionais)
- password: mínimo 6 caracteres (se fornecido)
- nome: máximo 100 caracteres
- email: formato válido, máximo 100 caracteres
- perfil: ADMINISTRADOR ou USUARIO
- ativo: boolean

## 🔧 Configuração para Produção

### MySQL
Altere as configurações em `application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/gestaoclubes
    driver-class-name: com.mysql.cj.jdbc.Driver
    username: seu_usuario
    password: sua_senha

  jpa:
    database-platform: org.hibernate.dialect.MySQLDialect
    hibernate:
      ddl-auto: validate

  h2:
    console:
      enabled: false
```

### JWT Secret
⚠️ **IMPORTANTE:** Gere uma nova chave secreta para produção:

```bash
# Gerar chave base64 de 256 bits
openssl rand -base64 64
```

Substitua em `application.yml`:
```yaml
security:
  jwt:
    secret-key: {SUA_CHAVE_GERADA}
```

## 🚀 Melhorias Futuras (Opcional)

- [ ] Implementar Refresh Token
- [ ] Adicionar paginação nos endpoints de listagem
- [ ] Implementar rate limiting
- [ ] Adicionar cache com Redis
- [ ] Implementar auditoria detalhada
- [ ] Adicionar logs de tentativas de login
- [ ] Implementar 2FA (Two-Factor Authentication)
- [ ] Adicionar testes unitários e de integração
- [ ] Implementar recuperação de senha por e-mail

## 📄 Licença

Este projeto foi desenvolvido para fins educacionais.

## 👨‍💻 Autor

Desenvolvido por **Erley** - Sistema de Gestão de Clubes

---

**Dúvidas?** Acesse a documentação interativa em: http://localhost:8080/swagger-ui.html
