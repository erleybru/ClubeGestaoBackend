
# 📋 Guia: Acesso Externo via IP e Arquivo import.sql

## 🗂️ Parte 1: Arquivo import.sql

### O que é?

O arquivo `src/main/resources/import.sql` é executado automaticamente pelo Hibernate após a criação das tabelas do banco de dados. Ele contém scripts SQL que:

- **Inserem usuários padrão** com senhas criptografadas em BCrypt
- **Populam dados iniciais** do banco de dados
- **É executado nativamente pelo Hibernate** (não precisa configuração no application.yml)

### Arquivo Criado

**Localização:** `src/main/resources/import.sql`

```sql
-- Inserir Usuarios com senhas criptografadas em BCrypt
-- Senha padrao: Adm!n@689
-- Hash BCrypt gerado com 10 rounds (strength=10)
-- Nota: Perfil eh um ENUM (STRING) armazenado na coluna 'perfil' da tabela 'usuarios'

INSERT INTO usuarios (id, username, password, nome, email, perfil, ativo, created_at, updated_at) VALUES (1, 'admin', '$2a$10$6/GehjIjpMAeUJOA1rTOT.4OBIfTZ6Uo4dHG6FOWuOJPiP95YPaoy', 'Administrador do Sistema', 'admin@gestaoclubes.com', 'ADMINISTRADOR', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO usuarios (id, username, password, nome, email, perfil, ativo, created_at, updated_at) VALUES (2, 'usuario', '$2a$10$6/GehjIjpMAeUJOA1rTOT.4OBIfTZ6Uo4dHG6FOWuOJPiP95YPaoy', 'Usuario Comum', 'usuario@gestaoclubes.com', 'USUARIO', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
```

### Credenciais Padrão

| Usuário | Senha | Perfil |
|---------|-------|--------|
| `admin` | `Adm!n@689` | ADMINISTRADOR |
| `usuario` | `Adm!n@689` | USUARIO |

⚠️ **Importante:** As senhas estão **criptografadas em BCrypt** (não são texto puro)

### Como Funciona

1. **Ao iniciar a aplicação:**
   - Hibernate executa `ddl-auto: create-drop` (recria o schema)
   - Hibernate automaticamente executa `import.sql` (insere dados iniciais)
   - A aplicação fica pronta com usuários padrão

2. **Nenhuma configuração adicional necessária:**
   ```yaml
   # O import.sql é carregado automaticamente pelo Hibernate
   # Não precisa configurar spring.sql.init.mode
   ```

3. **Se quiser desabilitar import.sql:**
   - Renomeie o arquivo para `import.sql.bak`
   - Ou delete o arquivo

### Diferença entre data.sql e import.sql

| Arquivo | Executado por | Configuração necessária | Momento |
|---------|---------------|------------------------|---------|
| `data.sql` | Spring Boot | `spring.sql.init.mode=always` | Após criação das tabelas (com defer-datasource-initialization) |
| `import.sql` | Hibernate | **Nenhuma** (automático) | Logo após criação das tabelas |

**Neste projeto usamos `import.sql`** por ser mais simples e nativo do Hibernate.

### Senhas Criptografadas em BCrypt

As senhas armazenadas NO BANCO estão em formato BCrypt (hashes criptografados):

**Senha original:** `Adm!n@689`

**Hash BCrypt (10 rounds - strength=10):**
- Hash: `$2a$10$6/GehjIjpMAeUJOA1rTOT.4OBIfTZ6Uo4dHG6FOWuOJPiP95YPaoy`

⚠️ **NUNCA armazene senhas em texto puro no banco de dados!**

### Como Gerar Hash BCrypt para Nova Senha

Se precisar de um novo hash BCrypt, crie um programa temporário:

```java
package br.eti.erley.gestaoclubes;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GenerarHashBCrypt {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(10);
        String senha = "SuaSenhaAqui";
        String hash = encoder.encode(senha);
        System.out.println("Senha: " + senha);
        System.out.println("Hash BCrypt: " + hash);
    }
}
```

Execute com:
```bash
mvnw.cmd compile
mvnw.cmd exec:java -Dexec.mainClass="br.eti.erley.gestaoclubes.GenerarHashBCrypt"
```

---

## 🌐 Parte 2: Acesso Externo via IP

### Alteração na Configuração

**Arquivo:** `src/main/resources/application.yml`

```yaml
server:
  address: 0.0.0.0    # 🔑 Permite escutar em TODAS as interfaces de rede
  port: 8080
```

### O que é `0.0.0.0`?

| Endereço | Significado | Acesso |
|----------|---|---|
| `127.0.0.1` ou `localhost` | Interface local | ✅ Apenas máquina local |
| `192.168.1.14` | IP específico | ✅ Apenas naquele IP |
| `0.0.0.0` | **Todas as interfaces** | ✅ Localhost, IP local, IP externo |

Quando configurado com `0.0.0.0`, o servidor escuta em:
- ✅ `http://localhost:8080`
- ✅ `http://127.0.0.1:8080`
- ✅ `http://192.168.1.14:8080`
- ✅ `http://SEU_IP_EXTERNO:8080` (se firewall permitir)

### Como Acessar

#### 1️⃣ Via Localhost (Na mesma máquina)

```bash
curl http://localhost:8080/swagger-ui/index.html
```

#### 2️⃣ Via IP Local (Rede local)

Descobra seu IP:

**Windows (CMD/PowerShell):**
```cmd
ipconfig | findstr /C:"IPv4"
```

**Linux/Mac:**
```bash
ifconfig
# ou
hostname -I
```

**Exemplo com IP 192.168.1.14:**

```bash
curl http://192.168.1.14:8080/swagger-ui/index.html
```

**No Navegador:**
```
http://192.168.1.14:8080/swagger-ui/index.html
```

#### 3️⃣ Via Postman

1. Abra Postman
2. Altere a URL para: `http://192.168.1.14:8080`
3. Teste qualquer endpoint

**Exemplo - Login:**
```
POST http://192.168.1.14:8080/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "Adm!n@689"
}
```

---

## 🛡️ Firewall (IMPORTANTE!)

Sem liberar porta 8080 no firewall, o acesso externo **NÃO funciona**.

### Windows Firewall

**Via PowerShell (Como Administrador):**

```powershell
# Adicionar regra (entrada)
netsh advfirewall firewall add rule name="Spring Boot Port 8080" `
  dir=in action=allow protocol=tcp localport=8080

# Remover regra (se necessário)
netsh advfirewall firewall delete rule name="Spring Boot Port 8080"

# Visualizar regra
netsh advfirewall firewall show rule name="Spring Boot Port 8080"
```

**Ou via GUI (Interface Gráfica):**

1. **Abra Windows Defender Firewall** (Busque "Firewall" no Windows)
2. Clique em **"Permitir um aplicativo através do firewall"**
3. Clique em **"Alterar configurações"** (requer Admin)
4. Clique em **"Permitir outro aplicativo"**
5. Procure por `java.exe` ou `javaw.exe`
6. Selecione e clique **"Adicionar"**
7. Clique **"OK"**

### Linux Firewall (UFW)

```bash
# Abrir porta 8080
sudo ufw allow 8080/tcp

# Fechar porta 8080
sudo ufw deny 8080/tcp

# Verificar status
sudo ufw status numbered
```

### Linux Firewall (iptables)

```bash
# Abrir porta 8080
sudo iptables -A INPUT -p tcp --dport 8080 -j ACCEPT

# Salvar regras (persistente)
sudo iptables-save > /etc/iptables/rules.v4
```

---

## 🔍 Testando Acesso Externo

### Checklist

```
☐ 1. Aplicação rodando: mvnw.cmd spring-boot:run
☐ 2. Porta 8080 liberada no firewall (se necessário)
☐ 3. Servidor configurado com: server.address: 0.0.0.0
☐ 4. Descobrir IP local (ipconfig | findstr IPv4)
☐ 5. Testar via curl, Postman ou navegador
```

### Teste via Curl

```bash
# Testar conexão
curl -I http://192.168.1.14:8080/swagger-ui/index.html

# Saída esperada:
# HTTP/1.1 200 OK
# ...
```

### Teste via Navegador

1. Abra o navegador
2. Digite: `http://192.168.1.14:8080/swagger-ui/index.html`
3. Você deve ver a documentação Swagger

### Teste via Postman

1. Novo request: **POST**
2. URL: `http://192.168.1.14:8080/auth/login`
3. Headers: `Content-Type: application/json`
4. Body (raw JSON):
   ```json
   {
     "username": "admin",
     "password": "Adm!n@689"
   }
   ```
5. Clique **Send**
6. Você deve receber um token JWT

---

## 🚨 Segurança: Produção vs Desenvolvimento

### ❌ NUNCA faça em PRODUÇÃO

```yaml
# ERRADO ❌
server:
  address: 0.0.0.0
  port: 8080  # Porta aberta sem proteção!
```

**Riscos:**
- Porta 8080 exposta publicamente
- Sem HTTPS/SSL
- Sem autenticação adicional
- Vulnerável a ataques

### ✅ CORRETO EM PRODUÇÃO

```yaml
# Opção 1: Usar Reverse Proxy
server:
  address: 127.0.0.1    # Somente localhost
  port: 8080            # Porta interna (não exposta)

# Nginx na frente:
# - Escuta em 0.0.0.0:443 (HTTPS)
# - Repassa para 127.0.0.1:8080 (HTTP interno)
```

**Configuração Reverse Proxy (Nginx):**

```nginx
server {
    listen 443 ssl http2;
    server_name seu-dominio.com;
    
    ssl_certificate /etc/ssl/certs/seu-cert.pem;
    ssl_certificate_key /etc/ssl/private/sua-key.pem;
    
    location / {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

### Checklist de Segurança em Produção

- ✅ Usar HTTPS (SSL/TLS)
- ✅ Certificado SSL válido
- ✅ Reverse Proxy (Nginx/Apache)
- ✅ Firewall configurado
- ✅ Server binding em `127.0.0.1` (não `0.0.0.0`)
- ✅ Senhas fortes para usuários
- ✅ JWT com expiração curta
- ✅ Logging e monitoring ativado
- ✅ Rate limiting implementado
- ✅ CORS configurado restritivamente

---

## 📊 Resumo de Configurações

### application.yml - Seção Relevante

```yaml
spring:
  # JPA/Hibernate
  jpa:
    hibernate:
      ddl-auto: create-drop          # Recria schema a cada restart
    # import.sql é carregado automaticamente - não precisa configurar

# Servidor
server:
  address: 0.0.0.0                   # ✅ Escuta em todas as interfaces
  port: 8080
```

---

## 🎯 Fluxo de Inicialização

```
1. Spring Boot inicia
   ↓
2. Hibernate cria schema (create-drop)
   ↓
3. Hibernate executa import.sql automaticamente
   ├─ Insere 2 usuários (admin e usuario)
   └─ Com perfis ENUM (ADMINISTRADOR e USUARIO)
   ↓
4. Aplicação fica pronta
   ↓
5. Servidor escuta em 0.0.0.0:8080
   ├─ Acessível via localhost:8080
   ├─ Acessível via 192.168.1.14:8080
   └─ Acessível via IP_externo:8080 (se firewall permitir)
```

---

## 📞 Troubleshooting

### Problema: "Connection refused"

```
curl: (7) Failed to connect to 192.168.1.14 port 8080
```

**Soluções:**
1. ✅ Verificar se aplicação está rodando: `mvnw.cmd spring-boot:run`
2. ✅ Verificar IP correto: `ipconfig | findstr IPv4`
3. ✅ Liberar firewall (se necessário): `netsh advfirewall firewall add rule...`
4. ✅ Verificar se server.address=0.0.0.0 está configurado

### Problema: Porta 8080 em uso

**Windows:**
```cmd
# Identificar processo
netstat -ano | findstr "8080"

# Matar processo (substitua PID pelo número encontrado)
taskkill /PID 12345 /F
```

### Problema: Credenciais não funcionam

**Solução:**
1. Verifique se o hash BCrypt no import.sql está correto
2. Gere um novo hash com o programa GenerarHashBCrypt
3. Atualize o import.sql com o novo hash
4. Reinicie a aplicação

---

## ✅ Confirmação de Funcionamento

Quando tudo estiver configurado, você verá no console:

```
Tomcat initialized with port 8080 (http)
Started on: 0.0.0.0 / 8080
```

E será capaz de acessar:
- ✅ `http://localhost:8080/swagger-ui/index.html`
- ✅ `http://192.168.1.14:8080/swagger-ui/index.html`
- ✅ `http://[SEU_IP]:8080/swagger-ui/index.html`

**Teste de Login:**
```bash
curl -X POST http://192.168.1.14:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"Adm!n@689"}'
```

**Resposta esperada:**
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "type": "Bearer",
  "expiresIn": 86400000,
  "username": "admin",
  "perfil": "ADMINISTRADOR"
}
```

---

## 🎯 Comandos Maven Wrapper (Windows 11)

Neste projeto, use sempre `mvnw.cmd` ao invés de `mvn`:

```bash
# Compilar
mvnw.cmd clean compile

# Build (sem testes)
mvnw.cmd clean package -DskipTests

# Iniciar aplicação
mvnw.cmd spring-boot:run

# Executar classe específica
mvnw.cmd exec:java -Dexec.mainClass="br.eti.erley.gestaoclubes.MinhaClasse"
```

---

**Desenvolvido com ❤️  - Acesso Externo Seguro e Dados Inicializados** 🎉

---

## 🌐 Parte 2: Acesso Externo via IP

### Alteração na Configuração

**Arquivo:** `src/main/resources/application.yml`

```yaml
server:
  address: 0.0.0.0    # 🔑 Permite escutar em TODAS as interfaces de rede
  port: 8080
```

### O que é `0.0.0.0`?

| Endereço | Significado | Acesso |
|----------|---|---|
| `127.0.0.1` ou `localhost` | Interface local | ✅ Apenas máquina local |
| `192.168.1.14` | IP específico | ✅ Apenas naquele IP |
| `0.0.0.0` | **Todas as interfaces** | ✅ Localhost, IP local, IP externo |

Quando configurado com `0.0.0.0`, o servidor escuta em:
- ✅ `http://localhost:8080`
- ✅ `http://127.0.0.1:8080`
- ✅ `http://192.168.1.14:8080`
- ✅ `http://SEU_IP_EXTERNO:8080` (se firewall permitir)

### Como Acessar

#### 1️⃣ Via Localhost (Na mesma máquina)

```bash
curl http://localhost:8080/swagger-ui/index.html
```

#### 2️⃣ Via IP Local (Rede local)

Descobra seu IP:

**Windows (PowerShell):**
```powershell
ipconfig
```
Procure por "IPv4 Address" na seção do seu adaptador de rede

**Linux/Mac:**
```bash
ifconfig
# ou
hostname -I
```

**Exemplo com IP 192.168.1.14:**

```bash
curl http://192.168.1.14:8080/swagger-ui/index.html
```

**No Navegador:**
```
http://192.168.1.14:8080/swagger-ui/index.html
```

#### 3️⃣ Via Postman

1. Abra Postman
2. Altere a URL para: `http://192.168.1.14:8080`
3. Teste qualquer endpoint

**Exemplo - Login:**
```
POST http://192.168.1.14:8080/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "Adm!n@689"
}
```

---

## 🛡️ Firewall (IMPORTANTE!)

Sem liberar porta 8080 no firewall, o acesso externo **NÃO funciona**.

### Windows Firewall

**Via PowerShell (Como Administrador):**

```powershell
# Adicionar regra (entrada)
netsh advfirewall firewall add rule name="Spring Boot Port 8080" `
  dir=in action=allow protocol=tcp localport=8080

# Remover regra (se necessário)
netsh advfirewall firewall delete rule name="Spring Boot Port 8080"

# Visualizar regra
netsh advfirewall firewall show rule name="Spring Boot Port 8080"
```

**Ou via GUI (Interface Gráfica):**

1. **Abra Windows Defender Firewall** (Busque "Firewall" no Windows)
2. Clique em **"Permitir um aplicativo através do firewall"**
3. Clique em **"Alterar configurações"** (requer Admin)
4. Clique em **"Permitir outro aplicativo"**
5. Procure por `java.exe` ou `javaw.exe`
6. Selecione e clique **"Adicionar"**
7. Clique **"OK"**

### Linux Firewall (UFW)

```bash
# Abrir porta 8080
sudo ufw allow 8080/tcp

# Fechar porta 8080
sudo ufw deny 8080/tcp

# Verificar status
sudo ufw status numbered
```

### Linux Firewall (iptables)

```bash
# Abrir porta 8080
sudo iptables -A INPUT -p tcp --dport 8080 -j ACCEPT

# Salvar regras (persistente)
sudo iptables-save > /etc/iptables/rules.v4
```

---

## 🔍 Testando Acesso Externo

### Checklist

```
☐ 1. Aplicação rodando: mvn spring-boot:run
☐ 2. Porta 8080 liberada no firewall
☐ 3. Servidor configurado com: server.address: 0.0.0.0
☐ 4. Descobrir IP local (ipconfig ou ifconfig)
☐ 5. Testar via curl, Postman ou navegador
```

### Teste via Curl

```bash
# Testar conexão
curl -I http://192.168.1.14:8080/swagger-ui/index.html

# Saída esperada:
# HTTP/1.1 200 OK
# ...
```

### Teste via Navegador

1. Abra o navegador
2. Digite: `http://192.168.1.14:8080/swagger-ui/index.html`
3. Você deve ver a documentação Swagger

### Teste via Postman

1. Novo request: **POST**
2. URL: `http://192.168.1.14:8080/auth/login`
3. Headers: `Content-Type: application/json`
4. Body (raw JSON):
   ```json
   {
     "username": "admin",
     "password": "Adm!n@689"
   }
   ```
5. Clique **Send**
6. Você deve receber um token JWT

---

## 🚨 Segurança: Produção vs Desenvolvimento

### ❌ NUNCA faça em PRODUÇÃO

```yaml
# ERRADO ❌
server:
  address: 0.0.0.0
  port: 8080  # Porta aberta sem proteção!
```

**Riscos:**
- Porta 8080 exposta publicamente
- Sem HTTPS/SSL
- Sem autenticação adicional
- Vulnerável a ataques

### ✅ CORRETO EM PRODUÇÃO

```yaml
# Opção 1: Usar Reverse Proxy
server:
  address: 127.0.0.1    # Somente localhost
  port: 8080            # Porta interna (não exposta)

# Nginx na frente:
# - Escuta em 0.0.0.0:443 (HTTPS)
# - Repassa para 127.0.0.1:8080 (HTTP interno)
```

**Configuração Reverse Proxy (Nginx):**

```nginx
server {
    listen 443 ssl http2;
    server_name seu-dominio.com;
    
    ssl_certificate /etc/ssl/certs/seu-cert.pem;
    ssl_certificate_key /etc/ssl/private/sua-key.pem;
    
    location / {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

### Checklist de Segurança em Produção

- ✅ Usar HTTPS (SSL/TLS)
- ✅ Certificado SSL válido
- ✅ Reverse Proxy (Nginx/Apache)
- ✅ Firewall configurado
- ✅ Server binding em `127.0.0.1` (não `0.0.0.0`)
- ✅ Senhas fortes para usuários
- ✅ JWT com expiração curta
- ✅ Logging e monitoring ativado
- ✅ Rate limiting implementado
- ✅ CORS configurado restritivamente

---

## 📊 Resumo de Configurações

### application.yml - Secção Relevante

```yaml
spring:
  # Dados de inicialização
  sql:
    init:
      mode: always                    # ✅ Executa data.sql
      data-locations: classpath:data.sql

  # JPA/Hibernate
  jpa:
    hibernate:
      ddl-auto: create-drop          # Recria schema a cada restart

# Servidor
server:
  address: 0.0.0.0                   # ✅ Escuta em todas as interfaces
  port: 8080
```

---

## 🎯 Fluxo de Inicialização

```
1. Spring Boot inicia
   ↓
2. Hibernate cria schema (create-drop)
   ↓
3. data.sql é executado
   ├─ Insere 2 perfis
   └─ Insere 2 usuários
   ↓
4. Aplicação fica pronta
   ↓
5. Servidor escuta em 0.0.0.0:8080
   ├─ Acessível via localhost:8080
   ├─ Acessível via 192.168.1.14:8080
   └─ Acessível via IP_externo:8080 (se firewall permitir)
```

---

## 📞 Troubleshooting

### Problema: "Connection refused"

```
curl: (7) Failed to connect to 192.168.1.14 port 8080
```

**Soluções:**
1. ✅ Verificar se aplicação está rodando: `mvn spring-boot:run`
2. ✅ Verificar IP correto: `ipconfig` (Windows) / `ifconfig` (Linux)
3. ✅ Liberar firewall: `netsh advfirewall firewall add rule...`
4. ✅ Verificar se server.address=0.0.0.0 está configurado

### Problema: "Permission denied" em Linux

**Solução:**
```bash
sudo mvn spring-boot:run  # Executar com privilégios
# ou
sudo ufw allow 8080/tcp   # Liberar porta no firewall
```

### Problema: Firewall bloqueando conexão

**Windows:**
1. Abra Windows Defender Firewall
2. Clique "Permitir um aplicativo"
3. Encontre `java.exe`
4. Marque "Private" e "Public"

**Linux:**
```bash
sudo ufw allow 8080/tcp
sudo ufw enable
sudo ufw status
```

---

## ✅ Confirmação de Funcionamento

Quando tudo estiver configurado, você verá:

```
2026-02-26 14:30:00  INFO  org.springframework.boot.Tomcat: Tomcat initialized with port(s): 8080 (http)
2026-02-26 14:30:00  INFO  org.springframework.boot.Servlet: Started on: 0.0.0.0 / 8080
```

E será capaz de acessar:
- ✅ `http://localhost:8080/swagger-ui/index.html`
- ✅ `http://192.168.1.14:8080/swagger-ui/index.html`
- ✅ `http://[SEU_IP]:8080/swagger-ui/index.html`

---

**Desenvolvido com ❤️  - Acesso Externo Seguro e Dados Inicializados** 🎉
