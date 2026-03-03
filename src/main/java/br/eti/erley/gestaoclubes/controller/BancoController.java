package br.eti.erley.gestaoclubes.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.eti.erley.gestaoclubes.dto.BancoRequestDTO;
import br.eti.erley.gestaoclubes.dto.BancoResponseDTO;
import br.eti.erley.gestaoclubes.dto.BancoUpdateDTO;
import br.eti.erley.gestaoclubes.service.BancoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/bancos")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Bancos", description = "Gerenciamento de bancos")
public class BancoController {

    private final BancoService bancoService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Criar banco", description = "Cria um novo banco no sistema")
    public ResponseEntity<BancoResponseDTO> create(@Valid @RequestBody BancoRequestDTO request) {
        BancoResponseDTO response = bancoService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Listar bancos", description = "Lista todos os bancos cadastrados")
    public ResponseEntity<List<BancoResponseDTO>> findAll() {
        List<BancoResponseDTO> bancos = bancoService.findAll();
        return ResponseEntity.ok(bancos);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Buscar banco por ID", description = "Retorna os detalhes de um banco específico")
    public ResponseEntity<BancoResponseDTO> findById(@PathVariable Long id) {
        BancoResponseDTO banco = bancoService.findById(id);
        return ResponseEntity.ok(banco);
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Atualizar banco", description = "Atualiza os dados de um banco existente")
    public ResponseEntity<BancoResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody BancoUpdateDTO request) {
        BancoResponseDTO response = bancoService.update(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Remover banco", description = "Remove um banco do sistema")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        bancoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
