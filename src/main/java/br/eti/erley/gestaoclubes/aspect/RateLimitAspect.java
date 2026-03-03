package br.eti.erley.gestaoclubes.aspect;

import br.eti.erley.gestaoclubes.annotation.RateLimit;
import br.eti.erley.gestaoclubes.exception.RateLimitExceededException;
import br.eti.erley.gestaoclubes.service.RateLimiterService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Aspecto AOP para aplicar rate limiting em métodos anotados com @RateLimit.
 * 
 * Intercepta chamadas de métodos anotados e verifica se o cliente (baseado no IP)
 * excedeu o limite de requisições permitidas.
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class RateLimitAspect {

    private final RateLimiterService rateLimiterService;

    /**
     * Intercepta métodos anotados com @RateLimit e aplica validação de taxa.
     * 
     * @param joinPoint Join point da execução
     * @param rateLimit Annotation com configurações de rate limit
     * @return Resultado da execução do método
     * @throws Throwable Se houver erro na execução
     */
    @Around("@annotation(rateLimit)")
    public Object enforceRateLimit(ProceedingJoinPoint joinPoint, RateLimit rateLimit) throws Throwable {
        
        HttpServletRequest request = getRequest();
        
        if (request == null) {
            // Se não há contexto de requisição, permite a execução
            log.debug("No HTTP request context found, skipping rate limit check");
            return joinPoint.proceed();
        }

        String ipAddress = extractClientIp(request);
        String endpoint = request.getRequestURI();
        int requestsPerHour = rateLimit.requestsPerHour();
        
        log.debug("Rate limit check for IP {} on endpoint {}. Limit: {} requests/hour",
                  ipAddress, endpoint, requestsPerHour);

        // Verifica se a requisição é permitida
        if (!rateLimiterService.isRequestAllowed(ipAddress, endpoint, requestsPerHour)) {
            long secondsToWait = rateLimiterService.getSecondsToWait(ipAddress, endpoint, requestsPerHour);
            
            String errorMessage = String.format(
                    "Limite de requisições excedido. Tente novamente em %d segundos.",
                    secondsToWait
            );
            
            log.warn(
                    "Rate limit exceeded for IP {} on endpoint {}. Must wait {} seconds",
                    ipAddress, endpoint, secondsToWait
            );
            
            throw new RateLimitExceededException(errorMessage);
        }

        // Requisição permitida, prossegue com a execução
        return joinPoint.proceed();
    }

    /**
     * Extrai o endereço IP real do cliente considerando proxies.
     * Verifica headers: X-Forwarded-For, X-Real-IP, etc.
     * 
     * @param request ServletRequest
     * @return IP address do cliente
     */
    private String extractClientIp(HttpServletRequest request) {
        // Verifica header X-Forwarded-For (usado por proxies/load balancers)
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            // Pega o primeiro IP (cliente original)
            return xForwardedFor.split(",")[0].trim();
        }

        // Verifica header X-Real-IP (nginx)
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }

        // Verifica header CF-Connecting-IP (Cloudflare)
        String cfConnectingIp = request.getHeader("CF-Connecting-IP");
        if (cfConnectingIp != null && !cfConnectingIp.isEmpty()) {
            return cfConnectingIp;
        }

        // Fallback para IP remoto padrão
        return request.getRemoteAddr();
    }

    /**
     * Obtém a requisição HTTP do contexto atual.
     * 
     * @return HttpServletRequest ou null se não disponível
     */
    private HttpServletRequest getRequest() {
        try {
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            
            if (attributes == null) {
                return null;
            }
            
            return attributes.getRequest();
        } catch (Exception e) {
            log.debug("Could not get HTTP request from context", e);
            return null;
        }
    }
}
