# 🏗️ Arquitetura do Sistema - Gestão de Clubes

## 📐 Visão Geral da Arquitetura

O sistema foi desenvolvido seguindo os princípios de **Clean Architecture** e **separação de responsabilidades**, dividido em camadas bem definidas.

```
┌─────────────────────────────────────────────────────────────┐
│                    CAMADA DE APRESENTAÇÃO                   │
│                     (Controllers)                            │
│  - AuthenticationController                                 │
│  - UsuarioController                                         │
└────────────────────┬────────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────────┐
│                   CAMADA DE SEGURANÇA                       │
│                     (Security)                               │
│  - JwtAuthenticationFilter                                   │
│  - SecurityConfig                                            │
│  - JwtService                                                │
│  - CustomUserDetailsService                                  │
└────────────────────┬────────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────────┐
│                   CAMADA DE NEGÓCIO                         │
│                     (Services)                               │
│  - AuthenticationService                                     │
│  - UsuarioService                                            │
└────────────────────┬────────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────────┐
│                  CAMADA DE PERSISTÊNCIA                     │
│                   (Repositories)                             │
│  - UsuarioRepository (Spring Data JPA)                       │
└────────────────────┬────────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────────┐
│                  CAMADA DE DADOS                            │
│                   (Database - H2)                            │
│  - Tabela: usuarios                                          │
└─────────────────────────────────────────────────────────────┘
```

## 📦 Estrutura de Pacotes

```
br.eti.erley.gestaoclubes/
│
├── config/                     # Configurações da aplicação
│   ├── DataInitializer.java   # Populador inicial do BD
│   ├── OpenApiConfig.java     # Configuração do Swagger
│   └── SecurityConfig.java    # Configuração de segurança
│
├── controller/                 # Camada de apresentação REST
│   ├── AuthenticationController.java
│   └── UsuarioController.java
│
├── dto/                        # Data Transfer Objects
│   ├── LoginRequestDTO.java
│   ├── LoginResponseDTO.java
│   ├── UsuarioRequestDTO.java
│   ├── UsuarioResponseDTO.java
│   └── UsuarioUpdateDTO.java
│
├── entity/                     # Entidades JPA
│   ├── Perfil.java            # Enum
│   └── Usuario.java
│
├── exception/                  # Tratamento de exceções
│   ├── DuplicateResourceException.java
│   ├── ErrorResponse.java
│   ├── GlobalExceptionHandler.java
│   └── ResourceNotFoundException.java
│
├── repository/                 # Camada de persistência
│   └── UsuarioRepository.java
│
├── security/                   # Componentes de segurança
│   ├── CustomUserDetailsService.java
│   ├── JwtAuthenticationFilter.java
│   └── JwtService.java
│
└── service/                    # Lógica de negócio
    ├── AuthenticationService.java
    └── UsuarioService.java
```

## 🔐 Fluxo de Autenticação JWT

### 1. Login (Autenticação)
```
┌──────┐      POST /auth/login       ┌──────────────┐
│Client│─────────────────────────────▶│AuthController│
└──────┘   {username, password}       └──────┬───────┘
                                             │
                                             ▼
                                    ┌─────────────────┐
                                    │AuthService      │
                                    │- authenticate() │
                                    └────────┬────────┘
                                             │
                    ┌────────────────────────┼──────────────────┐
                    │                        │                  │
                    ▼                        ▼                  ▼
         ┌──────────────────┐    ┌──────────────────┐  ┌───────────┐
         │AuthenticationMgr │    │UserDetailsService│  │JwtService │
         │- validate()      │    │- loadUser()      │  │- generate()│
         └──────────────────┘    └──────────────────┘  └───────────┘
                    │                        │                  │
                    └────────────────────────┼──────────────────┘
                                             │
                                             ▼
                                    ┌─────────────────┐
                                    │LoginResponseDTO │
                                    │- token          │
                                    │- type: Bearer   │
                                    │- expiresIn      │
                                    │- username       │
                                    │- perfil         │
                                    └─────────────────┘
```

### 2. Requisições Autenticadas
```
┌──────┐    GET /usuarios           ┌──────────────────┐
│Client│────────────────────────────▶│JwtAuthFilter     │
└──────┘  Authorization: Bearer XXX  └────────┬─────────┘
                                              │
                                              │ 1. Extract Token
                                              ▼
                                     ┌────────────────┐
                                     │JwtService      │
                                     │- validate()    │
                                     │- extractUser() │
                                     └────────┬───────┘
                                              │
                                              │ 2. Load User
                                              ▼
                                     ┌─────────────────┐
                                     │UserDetailsService│
                                     │- loadByUsername()│
                                     └────────┬────────┘
                                              │
                                              │ 3. Set Authentication
                                              ▼
                                     ┌──────────────────────┐
                                     │SecurityContext       │
                                     │- setAuthentication() │
                                     └──────────┬───────────┘
                                              │
                                              │ 4. Check Role
                                              ▼
                                     ┌──────────────────┐
                                     │@PreAuthorize     │
                                     │hasRole('ADMIN')  │
                                     └────────┬─────────┘
                                              │
                                              │ 5. Proceed
                                              ▼
                                     ┌──────────────────┐
                                     │UsuarioController │
                                     │- findAll()       │
                                     └──────────────────┘
```

## 🎯 Padrões de Projeto Utilizados

### 1. **DTO (Data Transfer Object)**
- Separa a representação interna (Entity) da externa (DTO)
- Previne exposição de dados sensíveis (password)
- Permite validação específica para entrada/saída

### 2. **Repository Pattern**
- Abstração da camada de persistência
- Spring Data JPA facilita operações CRUD
- Queries customizadas via métodos nomeados

### 3. **Service Pattern**
- Encapsula lógica de negócio
- Transações gerenciadas por @Transactional
- Reutilização de código

### 4. **Filter Pattern (Chain of Responsibility)**
- JwtAuthenticationFilter intercepta requisições
- Valida token antes de chegar ao controller
- Permite múltiplos filtros em cadeia

### 5. **Builder Pattern**
- Lombok @Builder para criação de objetos
- Facilita criação de DTOs e Entities
- Código mais limpo e legível

### 6. **Strategy Pattern**
- PasswordEncoder (BCrypt) é intercambiável
- AuthenticationProvider customizável
- Permite mudança de estratégia de autenticação

## 🔒 Camadas de Segurança

### Nível 1: CSRF Protection
- ✅ CSRF desabilitado para API stateless
- Requisições REST não mantêm estado de sessão

### Nível 2: CORS Configuration
- ✅ CORS configurado para permitir origens específicas
- Headers apropriados nas respostas

### Nível 3: JWT Authentication
- ✅ Token assinado com algoritmo HS512
- ✅ Tempo de expiração configurável (24h)
- ✅ Validação de assinatura e expiração

### Nível 4: Authorization (RBAC)
- ✅ Controle baseado em roles (ADMINISTRADOR, USUARIO)
- ✅ @PreAuthorize nos métodos
- ✅ SecurityFilterChain com regras de acesso

### Nível 5: Password Security
- ✅ BCrypt com strength 10
- ✅ Senhas nunca retornadas nas respostas
- ✅ Validação de força de senha

## 📊 Modelo de Dados

### Entidade: Usuario

```sql
CREATE TABLE usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    perfil VARCHAR(20) NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);
```

### Enum: Perfil
```java
ADMINISTRADOR("ROLE_ADMINISTRADOR")
USUARIO("ROLE_USUARIO")
```

## 🔄 Fluxo de Requisição Completo

```
1. Cliente faz requisição HTTP
   ↓
2. JwtAuthenticationFilter intercepta
   ↓
3. Extrai e valida token JWT
   ↓
4. Carrega UserDetails do banco
   ↓
5. Define Authentication no SecurityContext
   ↓
6. Controller recebe requisição
   ↓
7. @PreAuthorize valida permissões
   ↓
8. Service executa lógica de negócio
   ↓
9. Repository acessa banco de dados
   ↓
10. Resposta é convertida para DTO
   ↓
11. GlobalExceptionHandler trata erros
   ↓
12. Response JSON é retornado ao cliente
```

## 🛡️ Validações Implementadas

### Bean Validation (Jakarta Validation)
```java
@NotBlank    // Campo não pode ser vazio
@Size        // Tamanho mínimo/máximo
@Email       // Formato de email válido
@NotNull     // Não pode ser nulo
```

### Validações de Negócio
- Username único
- Email único
- Perfil válido (enum)
- Senha mínima de 6 caracteres

### Validações de Segurança
- Token JWT válido
- Token não expirado
- Usuário ativo
- Permissões adequadas

## 📈 Características de Qualidade

### Escalabilidade
- ✅ Stateless (sem sessão)
- ✅ Horizontal scaling ready
- ✅ Banco pode ser migrado para produção

### Manutenibilidade
- ✅ Código limpo e organizado
- ✅ Separação de responsabilidades
- ✅ Documentação Swagger automática
- ✅ Logs estruturados

### Segurança
- ✅ Autenticação forte
- ✅ Autorização granular
- ✅ Criptografia de senhas
- ✅ Proteção contra ataques comuns

### Testabilidade
- ✅ Camadas desacopladas
- ✅ Injeção de dependências
- ✅ Mocks facilitados
- ✅ Repository layer testável

## 🔧 Configurações Importantes

### application.yml
```yaml
# JWT
security.jwt.secret-key: [256-bit key]
security.jwt.expiration-time: 86400000 # 24h

# JPA
spring.jpa.hibernate.ddl-auto: create-drop # DEV
spring.jpa.show-sql: true # DEV

# Segurança CSRF
spring.security.csrf.enabled: false

# Session Policy
spring.security.stateless: true
```

## 🚀 Melhorias Futuras Sugeridas

### Curto Prazo
- [ ] Implementar Refresh Token
- [ ] Adicionar paginação com Pageable
- [ ] Implementar filtros de busca
- [ ] Adicionar testes unitários

### Médio Prazo
- [ ] Cache com Redis
- [ ] Rate limiting por usuário
- [ ] Auditoria completa (quem/quando/o que)
- [ ] Logs estruturados (ELK)

### Longo Prazo
- [ ] Autenticação OAuth2
- [ ] Multi-tenancy
- [ ] Microservices (se necessário)
- [ ] Mensageria (Kafka/RabbitMQ)

## 📚 Dependências Principais

| Dependência | Versão | Função |
|------------|--------|---------|
| Spring Boot | 4.0.3 | Framework principal |
| Spring Security | 6+ | Autenticação e autorização |
| Spring Data JPA | - | Persistência |
| JJWT | 0.12.5 | Geração e validação JWT |
| H2 Database | - | Banco em memória (DEV) |
| Lombok | - | Redução de boilerplate |
| Spring Validation | - | Validação de beans |
| SpringDoc OpenAPI | 3.0.1 | Documentação automática |

## 🎓 Conceitos Aplicados

1. **RESTful API** - Endpoints seguindo convenções REST
2. **HATEOAS** - Pronto para hipermídia (futuro)
3. **Clean Code** - Código legível e manutenível
4. **SOLID Principles** - Principalmente SRP e DIP
5. **DRY** - Don't Repeat Yourself
6. **KISS** - Keep It Simple, Stupid
7. **YAGNI** - You Aren't Gonna Need It

---

**Desenvolvido com ❤️ seguindo as melhores práticas de engenharia de software**
