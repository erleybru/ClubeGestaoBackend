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

import br.eti.erley.gestaoclubes.dto.PessoaRequestDTO;
import br.eti.erley.gestaoclubes.dto.PessoaResponseDTO;
import br.eti.erley.gestaoclubes.dto.PessoaUpdateDTO;
import br.eti.erley.gestaoclubes.service.PessoaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/pessoas")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Pessoas", description = "Acesso autenticado")
public class PessoaController {

    private final PessoaService pessoaService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Criar pessoa", description = "Cria um novo registro de pessoa")
    public ResponseEntity<PessoaResponseDTO> create(@Valid @RequestBody PessoaRequestDTO request) {
        PessoaResponseDTO response = pessoaService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Listar pessoas", description = "Lista todas as pessoas")
    public ResponseEntity<List<PessoaResponseDTO>> findAll() {
        List<PessoaResponseDTO> response = pessoaService.findAll();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Buscar pessoa por ID", description = "Retorna uma pessoa pelo ID")
    public ResponseEntity<PessoaResponseDTO> findById(@PathVariable Long id) {
        PessoaResponseDTO response = pessoaService.findById(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Atualizar pessoa", description = "Atualiza os dados de uma pessoa")
    public ResponseEntity<PessoaResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody PessoaUpdateDTO request) {
        PessoaResponseDTO response = pessoaService.update(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Remover pessoa", description = "Remove uma pessoa")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        pessoaService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
