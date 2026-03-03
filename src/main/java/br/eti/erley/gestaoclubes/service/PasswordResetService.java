package br.eti.erley.gestaoclubes.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.eti.erley.gestaoclubes.entity.PasswordResetToken;
import br.eti.erley.gestaoclubes.entity.Usuario;
import br.eti.erley.gestaoclubes.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordResetService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordResetTokenService passwordResetTokenService;
    private final EmailService emailService;
    private final UsuarioService usuarioService;

    @Transactional
    public void solicitarRecuperacaoSenha(String email) {
        log.info("Solicitação de recuperação de senha para email: {}", email);

        usuarioRepository.findByEmail(email).ifPresent(usuario -> {
            // Cria token de reset
            PasswordResetToken token = passwordResetTokenService.criarToken(usuario);

            // Envia email com o link de reset
            emailService.enviarEmailResetSenha(token, usuario.getEmail());

            log.info("Email de recuperação de senha enviado para: {}", email);
        });

        // Sempre retorna sucesso para evitar enumeração de usuários
        log.info("Processo de recuperação de senha finalizado para email: {}", email);
    }

    @Transactional
    public void redefinirSenha(String tokenString, String novaSenha, String confirmacaoNovaSenha) {
        log.info("Processando redefinição de senha com token");

        // Valida o token
        PasswordResetToken token = passwordResetTokenService.validarToken(tokenString);

        // Busca o usuário associado ao token
        Usuario usuario = token.getUsuario();

        // Redefine a senha do usuário
        usuarioService.redefinirSenhaComToken(usuario, novaSenha, confirmacaoNovaSenha);

        // Marca o token como utilizado
        passwordResetTokenService.marcarTokenComoUtilizado(token);

        log.info("Senha redefinida com sucesso para usuário: {}", usuario.getUsername());
    }
}
