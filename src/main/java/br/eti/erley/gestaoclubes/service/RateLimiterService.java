package br.eti.erley.gestaoclubes.service;

import com.google.common.util.concurrent.RateLimiter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Serviço para aplicar rate limiting baseado em IP e endpoint.
 * Utiliza Google Guava RateLimiter para gerenciar a taxa de requisições.
 * 
 * Implementação:
 * - Rate limit por IP source
 * - Suporta múltiplos endpoints com diferentes limites
 * - Em memória (não distribuído)
 */
@Slf4j
@Service
public class RateLimiterService {

    // Mapa de limiters: chave = "ip:endpoint", valor = RateLimiter
    private final Map<String, RateLimiter> limiters = new ConcurrentHashMap<>();

    /**
     * Verifica se uma requisição pode ser processada baseada no rate limit.
     * 
     * @param ipAddress Endereço IP do cliente
     * @param endpoint Endpoint sendo acessado (ex: "/auth/recuperar-senha")
     * @param requestsPerHour Número máximo de requisições por hora
     * @return true se a requisição é permitida, false caso contrário
     */
    public boolean isRequestAllowed(String ipAddress, String endpoint, int requestsPerHour) {
        String key = ipAddress + ":" + endpoint;
        
        // Cria um RateLimiter com o número de requisições por segundo
        // requestsPerHour / 3600 = requisições por segundo
        double permitsPerSecond = (double) requestsPerHour / 3600.0;
        
        RateLimiter limiter = limiters.computeIfAbsent(key, k -> RateLimiter.create(permitsPerSecond));
        
        // Tenta consumir 1 permit (requisição) sem bloquear
        boolean allowed = limiter.tryAcquire(1);
        
        if (!allowed) {
            log.warn("Rate limit exceeded for IP {} on endpoint {}. Limit: {} requests/hour",
                     ipAddress, endpoint, requestsPerHour);
            return false;
        }
        
        log.debug("Request allowed for IP {} on endpoint {}. Limit: {} requests/hour",
                  ipAddress, endpoint, requestsPerHour);
        
        return true;
    }

    /**
     * Retorna o tempo estimado de espera até que a próxima requisição seja permitida (em segundos).
     * 
     * @param ipAddress Endereço IP do cliente
     * @param endpoint Endpoint sendo acessado
     * @param requestsPerHour Número máximo de requisições por hora
     * @return Tempo de espera estimado em segundos
     */
    public long getSecondsToWait(String ipAddress, String endpoint, int requestsPerHour) {
        String key = ipAddress + ":" + endpoint;
        double permitsPerSecond = (double) requestsPerHour / 3600.0;
        
        RateLimiter limiter = limiters.computeIfAbsent(key, k -> RateLimiter.create(permitsPerSecond));
        
        // Calcula tempo de espera baseado na última requisição
        // Como não podemos obter diretamente, retornamos uma estimativa
        // Baseado na taxa de 1 requisição a cada (3600 / requestsPerHour) segundos
        long secondsPerRequest = 3600 / requestsPerHour;
        return Math.max(1, secondsPerRequest);
    }

    /**
     * Remove o limiter associado a um IP/endpoint (limpeza manual).
     * Útil para limpeza de memória em endpoints que não são mais utilizados.
     * 
     * @param ipAddress Endereço IP do cliente
     * @param endpoint Endpoint sendo acessado
     */
    public void resetLimiter(String ipAddress, String endpoint) {
        String key = ipAddress + ":" + endpoint;
        limiters.remove(key);
        log.info("Rate limit limiter reset for IP {} on endpoint {}", ipAddress, endpoint);
    }

    /**
     * Limpa todos os limiters (útil para testes e limpeza completa).
     */
    public void clearAllLimiters() {
        limiters.clear();
        log.info("All rate limit limiters cleared");
    }
}
