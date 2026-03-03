package br.eti.erley.gestaoclubes.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.eti.erley.gestaoclubes.annotation.RateLimit;
import br.eti.erley.gestaoclubes.dto.LoginRequestDTO;
import br.eti.erley.gestaoclubes.dto.LoginResponseDTO;
import br.eti.erley.gestaoclubes.dto.RecuperarSenhaRequestDTO;
import br.eti.erley.gestaoclubes.dto.ResetarSenhaRequestDTO;
import br.eti.erley.gestaoclubes.dto.RespostaGenericaDTO;
import br.eti.erley.gestaoclubes.service.AuthenticationService;
import br.eti.erley.gestaoclubes.service.PasswordResetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping({"/auth", "/api/auth"})
@RequiredArgsConstructor
@Tag(name = "Autenticação", description = "Endpoints de autenticação e recuperação de senha")
public class AuthenticationController {

    private final AuthenticationService authenticationService;
    private final PasswordResetService passwordResetService;

    @PostMapping("/login")
    @Operation(summary = "Realizar login", description = "Autentica um usuário e retorna um token JWT")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        LoginResponseDTO response = authenticationService.authenticate(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/recuperar-senha")
    @RateLimit(requestsPerHour = 5, description = "Limite de 5 requisições por hora para recuperação de senha")
    @Operation(summary = "Solicitar recuperação de senha", description = "Envia um email com link para recuperação de senha")
    public ResponseEntity<RespostaGenericaDTO> recuperarSenha(@Valid @RequestBody RecuperarSenhaRequestDTO request) {
        passwordResetService.solicitarRecuperacaoSenha(request.getEmail());
        return ResponseEntity.ok(RespostaGenericaDTO.of("Se o e-mail estiver cadastrado, você receberá instruções para redefinir sua senha."));
    }

    @PostMapping("/resetar-senha")
    @RateLimit(requestsPerHour = 5, description = "Limite de 5 requisições por hora para redefinição de senha")
    @Operation(summary = "Redefinir senha com token", description = "Redefine a senha utilizando um token válido")
    public ResponseEntity<RespostaGenericaDTO> resetarSenha(@Valid @RequestBody ResetarSenhaRequestDTO request) {
        passwordResetService.redefinirSenha(request.getToken(), request.getNovaSenha(), request.getConfirmacaoNovaSenha());
        return ResponseEntity.ok(RespostaGenericaDTO.of("Senha redefinida com sucesso."));
    }
}

