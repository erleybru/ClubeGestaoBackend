package br.eti.erley.gestaoclubes.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import br.eti.erley.gestaoclubes.service.PasswordResetService;
import br.eti.erley.gestaoclubes.service.RateLimiterService;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Testes de Integração - Recuperação de Senha")
class PasswordResetIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RateLimiterService rateLimiterService;

    @MockitoBean
    private PasswordResetService passwordResetService;

    @BeforeEach
    void setUp() {
        reset(passwordResetService);
        // Limpa o rate limiter antes de cada teste
        rateLimiterService.clearAllLimiters();
    }

    @Test
    @DisplayName("Deve solicitar recuperação de senha com email válido")
    void testSolicitarRecuperacaoSenhaComEmailValido() throws Exception {
        // Arrange
        String email = "usuario@example.com";
        String requestBody = "{\"email\": \"" + email + "\"}";

        doNothing().when(passwordResetService).solicitarRecuperacaoSenha(email);

        // Act & Assert
        mockMvc.perform(post("/auth/recuperar-senha")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Se o e-mail estiver cadastrado, você receberá instruções para redefinir sua senha."));

        // Verify
        verify(passwordResetService).solicitarRecuperacaoSenha(email);
    }

    @Test
    @DisplayName("Deve retornar erro 400 quando email é inválido")
    void testSolicitarRecuperacaoSenhaComEmailInvalido() throws Exception {
        // Arrange
        String requestBody = "{\"email\": \"email-invalido\"}";

        // Act & Assert
        mockMvc.perform(post("/auth/recuperar-senha")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Deve retornar erro 400 quando email vazio")
    void testSolicitarRecuperacaoSenhaComEmailVazio() throws Exception {
        // Arrange
        String requestBody = "{\"email\": \"\"}";

        // Act & Assert
        mockMvc.perform(post("/auth/recuperar-senha")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Deve redefinir senha com token válido")
    void testResetarSenhaComTokenValido() throws Exception {
        // Arrange
        String token = "valid-token-123";
        String novaSenha = "Nova@123Senha";
        String confirmacao = "Nova@123Senha";

        String requestBody = "{" +
                "\"token\": \"" + token + "\"," +
                "\"novaSenha\": \"" + novaSenha + "\"," +
                "\"confirmacaoNovaSenha\": \"" + confirmacao + "\"" +
                "}";

        doNothing().when(passwordResetService).redefinirSenha(token, novaSenha, confirmacao);

        // Act & Assert
        mockMvc.perform(post("/auth/resetar-senha")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Senha redefinida com sucesso."));

        // Verify
        verify(passwordResetService).redefinirSenha(token, novaSenha, confirmacao);
    }

    @Test
    @DisplayName("Deve retornar erro quando confirmação de senha não confere")
    void testResetarSenhaComConfirmacaoErrada() throws Exception {
        // Arrange
        String token = "valid-token-123";
        String novaSenha = "Nova@123Senha";
        String confirmacao = "Diferente@123";

        String requestBody = "{" +
                "\"token\": \"" + token + "\"," +
                "\"novaSenha\": \"" + novaSenha + "\"," +
                "\"confirmacaoNovaSenha\": \"" + confirmacao + "\"" +
                "}";

        doThrow(new RuntimeException("As senhas não conferem"))
                .when(passwordResetService).redefinirSenha(token, novaSenha, confirmacao);

        // Act & Assert
        mockMvc.perform(post("/auth/resetar-senha")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("Deve retornar erro quando token vazio")
    void testResetarSenhaComTokenVazio() throws Exception {
        // Arrange
        String requestBody = "{" +
                "\"token\": \"\"," +
                "\"novaSenha\": \"Nova@123Senha\"," +
                "\"confirmacaoNovaSenha\": \"Nova@123Senha\"" +
                "}";

        // Act & Assert
        mockMvc.perform(post("/auth/resetar-senha")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest());
    }
}
