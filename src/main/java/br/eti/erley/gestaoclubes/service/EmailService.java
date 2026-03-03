package br.eti.erley.gestaoclubes.service;

import org.springframework.core.env.Environment;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import br.eti.erley.gestaoclubes.entity.PasswordResetToken;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final Environment environment;

    public void enviarEmailResetSenha(PasswordResetToken token, String emailDestino) {
        try {
            String frontendUrl = environment.getProperty("app.password-reset.frontend-url");
            String resetLink = frontendUrl + "/resetar-senha?token=" + token.getToken();

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");
            helper.setFrom(environment.getProperty("spring.mail.username"));
            helper.setTo(emailDestino);
            helper.setSubject("Recuperação de Senha - Gestão de Clubes");
            helper.setText(construirCorpoEmailHtml(resetLink), true);

            mailSender.send(message);
            log.info("Email de recuperação de senha enviado para: {}", emailDestino);
        } catch (Exception e) {
            log.error("Erro ao enviar email de recuperação de senha para: {}", emailDestino, e);
            // Não joga exceção para evitar expor se o email foi enviado ou não
        }
    }

        private String construirCorpoEmailHtml(String resetLink) {
                return """
                                <html>
                                    <body style=\"font-family: Arial, sans-serif; color: #333;\">
                                        <h2>Recuperação de Senha</h2>
                                        <p>Olá,</p>
                                        <p>Você solicitou a recuperação de senha da sua conta no sistema Gestão de Clubes.</p>
                                        <p>Clique no botão abaixo para redefinir sua senha:</p>
                                        <p>
                                            <a href=\"%s\" style=\"display:inline-block;padding:10px 16px;background:#2563eb;color:#fff;text-decoration:none;border-radius:6px;\">Redefinir senha</a>
                                        </p>
                                        <p>Este link é válido por <strong>3 minutos</strong>.</p>
                                        <p>Se você não solicitou a recuperação de senha, ignore este email.</p>
                                        <p>Atenciosamente,<br/>Equipe de Gestão de Clubes</p>
                                    </body>
                                </html>
                                """.formatted(resetLink);
    }
}
