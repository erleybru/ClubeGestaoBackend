package br.eti.erley.gestaoclubes.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.eti.erley.gestaoclubes.entity.PasswordResetToken;
import br.eti.erley.gestaoclubes.entity.Perfil;
import br.eti.erley.gestaoclubes.entity.Usuario;
import br.eti.erley.gestaoclubes.exception.TokenExpiradoException;
import br.eti.erley.gestaoclubes.exception.TokenInvalidoException;
import br.eti.erley.gestaoclubes.exception.TokenJaUtilizadoException;
import br.eti.erley.gestaoclubes.repository.PasswordResetTokenRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes de Recuperação de Senha")
class RecuperacaoSenhaServiceTest {

    @Mock
    private PasswordResetTokenRepository tokenRepository;

    @InjectMocks
    private PasswordResetTokenService passwordResetTokenService;

    private Usuario usuarioTeste;
    private PasswordResetToken tokenValido;
    private String tokenString;

    @BeforeEach
    void setUp() {
        usuarioTeste = Usuario.builder()
                .id(1L)
                .username("testuser")
                .password("passwordHash")
                .nome("Teste User")
                .email("teste@example.com")
                .perfil(Perfil.USUARIO)
                .ativo(true)
                .build();

        tokenString = "abc123def456";
        tokenValido = PasswordResetToken.builder()
                .id(1L)
                .token(tokenString)
                .usuario(usuarioTeste)
                .dataExpiracao(LocalDateTime.now().plusMinutes(5))
                .utilizado(false)
                .build();
    }

    @Test
    @DisplayName("Deve criar token de reset com sucesso")
    void testCriarTokenComSucesso() {
        // Arrange
        when(tokenRepository.save(any(PasswordResetToken.class))).thenReturn(tokenValido);

        // Act
        PasswordResetToken token = passwordResetTokenService.criarToken(usuarioTeste);

        // Assert
        assertNotNull(token);
        assertNotNull(token.getToken());
        assertEquals(usuarioTeste.getId(), token.getUsuario().getId());
        assertFalse(token.getUtilizado());

        // Verify
        verify(tokenRepository).deleteByUsuarioId(usuarioTeste.getId());
        verify(tokenRepository).save(any(PasswordResetToken.class));
    }

    @Test
    @DisplayName("Deve validar token expirado e lançar exceção")
    void testValidarTokenExpirado() {
        // Arrange
        PasswordResetToken tokenExpirado = PasswordResetToken.builder()
                .token(tokenString)
                .usuario(usuarioTeste)
                .dataExpiracao(LocalDateTime.now().minusMinutes(1))
                .utilizado(false)
                .build();

        when(tokenRepository.findByToken(tokenString))
                .thenReturn(java.util.Optional.of(tokenExpirado));

        // Act & Assert
        assertThrows(TokenExpiradoException.class,
                () -> passwordResetTokenService.validarToken(tokenString));
    }

    @Test
    @DisplayName("Deve validar token já utilizado e lançar exceção")
    void testValidarTokenJaUtilizado() {
        // Arrange
        PasswordResetToken tokenUtilizado = PasswordResetToken.builder()
                .token(tokenString)
                .usuario(usuarioTeste)
                .dataExpiracao(LocalDateTime.now().plusMinutes(5))
                .utilizado(true)
                .build();

        when(tokenRepository.findByToken(tokenString))
                .thenReturn(java.util.Optional.of(tokenUtilizado));

        // Act & Assert
        assertThrows(TokenJaUtilizadoException.class,
                () -> passwordResetTokenService.validarToken(tokenString));
    }

    @Test
    @DisplayName("Deve lançar exceção quando token não existe")
    void testValidarTokenInexistente() {
        // Arrange
        when(tokenRepository.findByToken("tokenInexistente"))
                .thenReturn(java.util.Optional.empty());

        // Act & Assert
        assertThrows(TokenInvalidoException.class,
                () -> passwordResetTokenService.validarToken("tokenInexistente"));
    }

    @Test
    @DisplayName("Deve validar token válido com sucesso")
    void testValidarTokenValido() {
        // Arrange
        when(tokenRepository.findByToken(tokenString))
                .thenReturn(java.util.Optional.of(tokenValido));

        // Act
        PasswordResetToken token = passwordResetTokenService.validarToken(tokenString);

        // Assert
        assertNotNull(token);
        assertEquals(tokenString, token.getToken());
        assertFalse(token.getUtilizado());

        // Verify
        verify(tokenRepository).findByToken(tokenString);
    }

    @Test
    @DisplayName("Deve marcar token como utilizado")
    void testMarcarTokenComoUtilizado() {
        // Arrange
        when(tokenRepository.save(any(PasswordResetToken.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        passwordResetTokenService.marcarTokenComoUtilizado(tokenValido);

        // Assert
        assertTrue(tokenValido.getUtilizado());

        // Verify
        verify(tokenRepository).save(any(PasswordResetToken.class));
    }

    @Test
    @DisplayName("Deve validar se token está válido com método isValido")
    void testMetodoIsValidoToken() {
        // Arrange & Act
        boolean valido = tokenValido.isValido();

        // Assert
        assertTrue(valido);
    }

    @Test
    @DisplayName("Token expirado deve retornar false em isValido")
    void testIsValidoComTokenExpirado() {
        // Arrange
        PasswordResetToken tokenExpirado = PasswordResetToken.builder()
                .token(tokenString)
                .usuario(usuarioTeste)
                .dataExpiracao(LocalDateTime.now().minusMinutes(1))
                .utilizado(false)
                .build();

        // Act
        boolean valido = tokenExpirado.isValido();

        // Assert
        assertFalse(valido);
    }

    @Test
    @DisplayName("Token utilizado deve retornar false em isValido")
    void testIsValidoComTokenUtilizado() {
        // Arrange
        PasswordResetToken tokenUtilizado = PasswordResetToken.builder()
                .token(tokenString)
                .usuario(usuarioTeste)
                .dataExpiracao(LocalDateTime.now().plusMinutes(5))
                .utilizado(true)
                .build();

        // Act
        boolean valido = tokenUtilizado.isValido();

        // Assert
        assertFalse(valido);
    }
}
