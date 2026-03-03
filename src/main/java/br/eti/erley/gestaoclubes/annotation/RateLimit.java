package br.eti.erley.gestaoclubes.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation para aplicar rate limiting a endpoints específicos.
 * 
 * Exemplo de uso:
 * @RateLimit(requestsPerHour = 5)
 * @PostMapping("/recuperar-senha")
 * public ResponseEntity<RespostaGenericaDTO> recuperarSenha(...) { }
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {
    
    /**
     * Número máximo de requisições permitidas por hora.
     * Padrão: 5 requisições por hora
     */
    int requestsPerHour() default 5;
    
    /**
     * Descrição do rate limit para logging e documentação
     */
    String description() default "";
}
