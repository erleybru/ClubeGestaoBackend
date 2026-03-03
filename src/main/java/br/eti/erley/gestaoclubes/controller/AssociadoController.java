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

import br.eti.erley.gestaoclubes.dto.AssociadoRequestDTO;
import br.eti.erley.gestaoclubes.dto.AssociadoResponseDTO;
import br.eti.erley.gestaoclubes.dto.AssociadoUpdateDTO;
import br.eti.erley.gestaoclubes.service.AssociadoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/associados")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Associados", description = "Acesso autenticado")
public class AssociadoController {

    private final AssociadoService associadoService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Criar associado", description = "Cria um novo associado")
    public ResponseEntity<AssociadoResponseDTO> create(@Valid @RequestBody AssociadoRequestDTO request) {
        AssociadoResponseDTO response = associadoService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Listar associados", description = "Lista todos os associados")
    public ResponseEntity<List<AssociadoResponseDTO>> findAll() {
        List<AssociadoResponseDTO> response = associadoService.findAll();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Buscar associado por ID", description = "Retorna um associado pelo ID")
    public ResponseEntity<AssociadoResponseDTO> findById(@PathVariable Long id) {
        AssociadoResponseDTO response = associadoService.findById(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Atualizar associado", description = "Atualiza os dados de um associado")
    public ResponseEntity<AssociadoResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody AssociadoUpdateDTO request) {
        AssociadoResponseDTO response = associadoService.update(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Remover associado", description = "Remove um associado")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        associadoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
