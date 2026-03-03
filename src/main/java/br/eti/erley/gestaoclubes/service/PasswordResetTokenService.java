package br.eti.erley.gestaoclubes.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.eti.erley.gestaoclubes.entity.PasswordResetToken;
import br.eti.erley.gestaoclubes.entity.Usuario;
import br.eti.erley.gestaoclubes.exception.TokenExpiradoException;
import br.eti.erley.gestaoclubes.exception.TokenInvalidoException;
import br.eti.erley.gestaoclubes.exception.TokenJaUtilizadoException;
import br.eti.erley.gestaoclubes.repository.PasswordResetTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordResetTokenService {

    private final PasswordResetTokenRepository passwordResetTokenRepository;

    @Value("${app.password-reset.token-expiration-minutes:3}")
    private int tokenExpirationMinutes;

    @Transactional
    public PasswordResetToken criarToken(Usuario usuario) {
        log.info("Criando token de reset de senha para usuário: {}", usuario.getUsername());

        // Limpa tokens antigos não utilizados
        passwordResetTokenRepository.deleteByUsuarioId(usuario.getId());

        PasswordResetToken token = PasswordResetToken.criarToken(usuario, tokenExpirationMinutes);
        return passwordResetTokenRepository.save(token);
    }

    @Transactional(readOnly = true)
    public PasswordResetToken validarToken(String tokenString) {
        log.info("Validando token de reset de senha");

        PasswordResetToken token = passwordResetTokenRepository.findByToken(tokenString)
                .orElseThrow(() -> new TokenInvalidoException("Token inválido ou não encontrado"));

        if (token.getUtilizado()) {
            throw new TokenJaUtilizadoException("Token já foi utilizado");
        }

        if (LocalDateTime.now().isAfter(token.getDataExpiracao())) {
            throw new TokenExpiradoException("Token expirado. Solicite um novo.");
        }

        return token;
    }

    @Transactional
    public void marcarTokenComoUtilizado(PasswordResetToken token) {
        log.info("Marcando token como utilizado");
        token.marcarComoUtilizado();
        passwordResetTokenRepository.save(token);
    }
}
