package br.eti.erley.gestaoclubes.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.eti.erley.gestaoclubes.dto.AlterarSenhaRequestDTO;
import br.eti.erley.gestaoclubes.dto.RespostaGenericaDTO;
import br.eti.erley.gestaoclubes.dto.UsuarioRequestDTO;
import br.eti.erley.gestaoclubes.dto.UsuarioResponseDTO;
import br.eti.erley.gestaoclubes.dto.UsuarioUpdateDTO;
import br.eti.erley.gestaoclubes.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping({"/usuarios", "/api/usuarios"})
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Usuários", description = "Gerenciamento de usuários (Apenas ADMINISTRADOR)")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Criar usuário", description = "Cria um novo usuário no sistema")
    public ResponseEntity<UsuarioResponseDTO> create(@Valid @RequestBody UsuarioRequestDTO request) {
        UsuarioResponseDTO response = usuarioService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Listar usuários", description = "Lista todos os usuários cadastrados")
    public ResponseEntity<List<UsuarioResponseDTO>> findAll() {
        List<UsuarioResponseDTO> usuarios = usuarioService.findAll();
        return ResponseEntity.ok(usuarios);
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Dados do usuário autenticado", description = "Retorna os dados do usuário autenticado")
    public ResponseEntity<UsuarioResponseDTO> me() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UsuarioResponseDTO usuario = usuarioService.findByUsername(authentication.getName());
        return ResponseEntity.ok(usuario);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Buscar usuário por ID", description = "Retorna os detalhes de um usuário específico")
    public ResponseEntity<UsuarioResponseDTO> findById(@PathVariable Long id) {
        UsuarioResponseDTO usuario = usuarioService.findById(id);
        return ResponseEntity.ok(usuario);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Atualizar usuário", description = "Atualiza os dados de um usuário existente")
    public ResponseEntity<UsuarioResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioUpdateDTO request) {
        UsuarioResponseDTO response = usuarioService.update(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Remover usuário", description = "Remove um usuário do sistema")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        usuarioService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/me/senha")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Alterar senha", description = "Permite que o usuário autenticado altere sua própria senha")
    public ResponseEntity<RespostaGenericaDTO> alterarSenha(@Valid @RequestBody AlterarSenhaRequestDTO request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        // Obtém o usuário autenticado
        UsuarioResponseDTO usuarioDto = usuarioService.findByUsername(authentication.getName());
        
        // Chama o serviço para alterar a senha
        usuarioService.alterarSenha(usuarioDto.getId(), request.getSenhaAtual(), request.getNovaSenha(), request.getConfirmacaoNovaSenha());
        
        return ResponseEntity.ok(RespostaGenericaDTO.of("Senha alterada com sucesso."));
    }
}
