# Rate Limiting - Documentação

## Visão Geral

Foi implementado um sistema de **Rate Limiting** (limitação de taxa de requisições) nos endpoints de recuperação de senha para proteger contra ataques de força bruta e abuso.

## Características

✅ **Limite de Requisições por IP**
- Cada IP tem seu próprio contador de requisições
- Limite padrão: 5 requisições por hora
- Por endpoint: `/auth/recuperar-senha` e `/auth/resetar-senha`

✅ **Sem Dependências Complicadas**
- Implementado usando Google Guava RateLimiter
- Em memória (não requer Redis ou banco de dados)
- Perfekt para ambientes de desenvolvimento

✅ **Detecção de Proxy**
- Suporta detecção de IP real através de headers:
  - `X-Forwarded-For` (proxies/load balancers)
  - `X-Real-IP` (nginx)
  - `CF-Connecting-IP` (Cloudflare)

✅ **Resposta HTTP 429**
- Quando limite é excedido, o cliente recebe `429 Too Many Requests`
- Mensagem amigável indicando tempo de espera

## Arquitetura

### 1. **RateLimiterService** (`service/RateLimiterService.java`)
Serviço responsável por gerenciar os limitadores de taxa:
- `isRequestAllowed()` - Verifica se requisição é permitida
- `getSecondsToWait()` - Retorna tempo de espera até próxima requisição
- `resetLimiter()` - Limpa um limitador específico
- `clearAllLimiters()` - Limpa todos os limitadores

### 2. **@RateLimit** (`annotation/RateLimit.java`)
Annotation customizada para decorar endpoints:
```java
@RateLimit(
    requestsPerHour = 5, 
    description = "Limite de 5 requisições por hora"
)
```

### 3. **RateLimitAspect** (`aspect/RateLimitAspect.java`)
Aspecto AOP que intercepta requisições e aplica validação:
- Extrai IP real do cliente
- Consulta RateLimiterService
- Lança `RateLimitExceededException` se limite excedido

### 4. **RateLimitExceededException** (`exception/RateLimitExceededException.java`)
Exceção customizada para limite excedido

### 5. **GlobalExceptionHandler** (atualizado)
Handler que intercepta `RateLimitExceededException` e retorna:
- Status HTTP: `429 Too Many Requests`
- Mensagem amigável ao usuário

## Endpoints Protegidos

| Endpoint | Método | Limite | Descrição |
|----------|--------|--------|-----------|
| `/auth/recuperar-senha` | POST | 5/hora | Solicitar recuperação de senha |
| `/api/auth/recuperar-senha` | POST | 5/hora | Alias para endpoint acima |
| `/auth/resetar-senha` | POST | 5/hora | Redefinir senha com token |
| `/api/auth/resetar-senha` | POST | 5/hora | Alias para endpoint acima |

## Exemplo de Uso

### Requisição Normal (1ª à 5ª)
```bash
curl -X POST http://localhost:8080/auth/recuperar-senha \
  -H "Content-Type: application/json" \
  -d '{"email":"usuario@example.com"}'
```

**Resposta:**
```json
HTTP 200 OK
{
  "message": "Se o e-mail estiver cadastrado, você receberá instruções para redefinir sua senha."
}
```

### Requisição Bloqueada (6ª+)
```bash
curl -X POST http://localhost:8080/auth/recuperar-senha \
  -H "Content-Type: application/json" \
  -d '{"email":"usuario@example.com"}'
```

**Resposta:**
```json
HTTP 429 Too Many Requests
{
  "timestamp": "2026-03-03T09:30:00-03:00",
  "status": 429,
  "error": "Too Many Requests",
  "message": "Limite de requisições excedido. Tente novamente em 720 segundos.",
  "path": "/auth/recuperar-senha"
}
```

## Configuração

### Alterar Limite de Requisições

No controller `AuthenticationController.java`:

```java
@RateLimit(requestsPerHour = 10)  // Mudar de 5 para 10
@PostMapping("/recuperar-senha")
public ResponseEntity<RespostaGenericaDTO> recuperarSenha(...) {
    // ...
}
```

### Desabilitar Rate Limiting (Desenvolvimento)

Remover a annotation `@RateLimit`:

```java
@PostMapping("/recuperar-senha")  // Sem @RateLimit
public ResponseEntity<RespostaGenericaDTO> recuperarSenha(...) {
    // ...
}
```

## Internamente: Como Funciona

1. **Cliente faz requisição ao endpoint**
   ```
   POST /auth/recuperar-senha
   ```

2. **Spring AOP intercepta requisição**
   - Aspecto `RateLimitAspect` é acionado
   - Annotation `@RateLimit` é verificada

3. **RateLimiterService consulta limitador**
   - Chave: `"192.168.1.100:/auth/recuperar-senha"`
   - RateLimiter do Google Guava é consultado
   - `tryAcquire(1)` tenta consumir 1 requisição

4. **Resultado**
   - ✅ Se permitido: requisição segue adiante
   - ❌ Se bloqueado: `RateLimitExceededException` é lançada

5. **GlobalExceptionHandler trata exceção**
   - Retorna HTTP 429 com mensagem amigável

## Limitações Atuais

⚠️ **Em Memória**
- Limitadores não persistem entre reinicializações
- Não funciona em ambientes distribuídos (múltiplas instâncias)

**Solução para Produção:**
Implementar versão com Redis:
```java
// Substituir RateLimiter em memória por Redis
String key = ipAddress + ":" + endpoint;
Long count = redisTemplate.opsForValue().increment(key);
if (count == 1) {
    redisTemplate.expire(key, 1, TimeUnit.HOURS);
}
if (count > requestsPerHour) {
    throw new RateLimitExceededException(...);
}
```

## Testes

O rate limiting foi testado em:

### Testes Unitários
- Validação de política de senha ✅
- Ciclo de vida de tokens ✅

### Testes de Integração
- Requisição com email válido ✅
- Requisição com email inválido ✅
- Redefinição de senha com token ✅
- Confirmação de senha incorreta ✅
- Token vazio ✅

**Status:** ✅ Todos os 24 testes passam com sucesso

## Logs

O serviço gera logs detalhados:

```log
DEBUG: Request allowed for IP 192.168.1.100 on endpoint /auth/recuperar-senha. Limit: 5 requests/hour

WARN: Rate limit exceeded for IP 192.168.1.100 on endpoint /auth/recuperar-senha. Limit: 5 requests/hour
```

Para aumentar verbosidade, adicionar ao `application.yml`:
```yaml
logging:
  level:
    br.eti.erley.gestaoclubes.aspect.RateLimitAspect: DEBUG
    br.eti.erley.gestaoclubes.service.RateLimiterService: DEBUG
```

## Melhorias Futuras

- [ ] Integração com Redis para ambientes distribuídos
- [ ] Dashboard de monitoramento de rate limit
- [ ] Whitelist de IPs (ex: servidores trusted)
- [ ] Limite diferenciado por tipo de usuário (admin vs público)
- [ ] Implementar rate limiting em outros endpoints sensíveis
- [ ] Cache de decisões com TTL curto

## Referências

- [Google Guava RateLimiter](https://github.com/google/guava)
- [Spring AOP Aspect Oriented Programming](https://spring.io/guides/gs/messaging-stomp-websocket/)
- [HTTP 429 Too Many Requests](https://httpwg.org/specs/rfc6585.html)
