package br.eti.erley.gestaoclubes.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import br.eti.erley.gestaoclubes.entity.Perfil;
import br.eti.erley.gestaoclubes.entity.Usuario;
import br.eti.erley.gestaoclubes.exception.SenhaAtualInvalidaException;
import br.eti.erley.gestaoclubes.exception.SenhaFracaException;
import br.eti.erley.gestaoclubes.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes de Alteração de Senha")
class AlteracaoSenhaServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    private Usuario usuarioTeste;
    private Long usuarioId = 1L;
    private String senhaAtualHash = "$2a$10$encryptedPassword";
    private String novaSenhaValida = "Nova@123Senha";

    @BeforeEach
    void setUp() {
        usuarioTeste = Usuario.builder()
                .id(usuarioId)
                .username("testuser")
                .password(senhaAtualHash)
                .nome("Teste User")
                .email("teste@example.com")
                .perfil(Perfil.USUARIO)
                .ativo(true)
                .build();
    }

    @Test
    @DisplayName("Deve alterar senha com sucesso quando dados válidos")
    void testAlterarSenhaComSucesso() {
        // Arrange
        when(usuarioRepository.findById(usuarioId)).thenReturn(java.util.Optional.of(usuarioTeste));
        when(passwordEncoder.matches("senhaAtual123", senhaAtualHash)).thenReturn(true);
        when(passwordEncoder.matches(novaSenhaValida, senhaAtualHash)).thenReturn(false);
        when(passwordEncoder.encode(novaSenhaValida)).thenReturn("newHashedPassword");
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuarioTeste);

        // Act & Assert
        assertDoesNotThrow(() -> usuarioService.alterarSenha(usuarioId, "senhaAtual123", novaSenhaValida, novaSenhaValida));

        // Verify
        verify(usuarioRepository).findById(usuarioId);
        verify(passwordEncoder).matches("senhaAtual123", senhaAtualHash);
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    @DisplayName("Deve lançar exceção quando senha atual está incorreta")
    void testAlterarSenhaComSenhaAtualIncorreta() {
        // Arrange
        when(usuarioRepository.findById(usuarioId)).thenReturn(java.util.Optional.of(usuarioTeste));
        when(passwordEncoder.matches("senhaErrada", senhaAtualHash)).thenReturn(false);

        // Act & Assert
        assertThrows(SenhaAtualInvalidaException.class,
                () -> usuarioService.alterarSenha(usuarioId, "senhaErrada", novaSenhaValida, novaSenhaValida));
    }

    @Test
    @DisplayName("Deve lançar exceção quando senhas não conferem")
    void testAlterarSenhaQuandoSenhasNaoConferem() {
        // Arrange
        when(usuarioRepository.findById(usuarioId)).thenReturn(java.util.Optional.of(usuarioTeste));
        when(passwordEncoder.matches("senhaAtual123", senhaAtualHash)).thenReturn(true);

        // Act & Assert
        assertThrows(SenhaFracaException.class,
                () -> usuarioService.alterarSenha(usuarioId, "senhaAtual123", novaSenhaValida, "senhaErrante"));
    }

    @Test
    @DisplayName("Deve lançar exceção quando nova senha é igual à atual")
    void testAlterarSenhaQuandoNovaSenhaEhIgualAoAtual() {
        // Arrange
        when(usuarioRepository.findById(usuarioId)).thenReturn(java.util.Optional.of(usuarioTeste));
        when(passwordEncoder.matches("senhaAtual123", senhaAtualHash)).thenReturn(true);
        when(passwordEncoder.matches(novaSenhaValida, senhaAtualHash)).thenReturn(true);

        // Act & Assert
        assertThrows(SenhaFracaException.class,
                () -> usuarioService.alterarSenha(usuarioId, "senhaAtual123", novaSenhaValida, novaSenhaValida));
    }

    @Test
    @DisplayName("Deve validar política de senha - mínimo 8 caracteres")
    void testValidacaoPoliticaSenhaMinimo8Caracteres() {
        // Arrange
        when(usuarioRepository.findById(usuarioId)).thenReturn(java.util.Optional.of(usuarioTeste));
        when(passwordEncoder.matches("senhaAtual123", senhaAtualHash)).thenReturn(true);
        when(passwordEncoder.matches("Abc@123", senhaAtualHash)).thenReturn(false);

        // Act & Assert
        assertThrows(SenhaFracaException.class,
                () -> usuarioService.alterarSenha(usuarioId, "senhaAtual123", "Abc@123", "Abc@123"));
    }

    @Test
    @DisplayName("Deve validar política de senha - deve conter letra maiúscula")
    void testValidacaoPoliticaSenhaMaiuscula() {
        // Arrange
        when(usuarioRepository.findById(usuarioId)).thenReturn(java.util.Optional.of(usuarioTeste));
        when(passwordEncoder.matches("senhaAtual123", senhaAtualHash)).thenReturn(true);
        when(passwordEncoder.matches("nova@123senha", senhaAtualHash)).thenReturn(false);

        // Act & Assert
        assertThrows(SenhaFracaException.class,
                () -> usuarioService.alterarSenha(usuarioId, "senhaAtual123", "nova@123senha", "nova@123senha"));
    }

    @Test
    @DisplayName("Deve validar política de senha - deve conter número")
    void testValidacaoPoliticaSenhaNumero() {
        // Arrange
        when(usuarioRepository.findById(usuarioId)).thenReturn(java.util.Optional.of(usuarioTeste));
        when(passwordEncoder.matches("senhaAtual123", senhaAtualHash)).thenReturn(true);
        when(passwordEncoder.matches("Nova@Senha", senhaAtualHash)).thenReturn(false);

        // Act & Assert
        assertThrows(SenhaFracaException.class,
                () -> usuarioService.alterarSenha(usuarioId, "senhaAtual123", "Nova@Senha", "Nova@Senha"));
    }

    @Test
    @DisplayName("Deve validar política de senha - deve conter caractere especial")
    void testValidacaoPoliticaSenhaCaractereEspecial() {
        // Arrange
        when(usuarioRepository.findById(usuarioId)).thenReturn(java.util.Optional.of(usuarioTeste));
        when(passwordEncoder.matches("senhaAtual123", senhaAtualHash)).thenReturn(true);
        when(passwordEncoder.matches("Nova123Senha", senhaAtualHash)).thenReturn(false);

        // Act & Assert
        assertThrows(SenhaFracaException.class,
                () -> usuarioService.alterarSenha(usuarioId, "senhaAtual123", "Nova123Senha", "Nova123Senha"));
    }
}
