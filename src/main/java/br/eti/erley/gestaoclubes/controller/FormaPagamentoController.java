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

import br.eti.erley.gestaoclubes.dto.FormaPagamentoRequestDTO;
import br.eti.erley.gestaoclubes.dto.FormaPagamentoResponseDTO;
import br.eti.erley.gestaoclubes.dto.FormaPagamentoUpdateDTO;
import br.eti.erley.gestaoclubes.service.FormaPagamentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/formas-pagamento")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Formas de Pagamento", description = "Gerenciamento de formas de pagamento")
public class FormaPagamentoController {

    private final FormaPagamentoService formaPagamentoService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Criar forma de pagamento", description = "Cria uma nova forma de pagamento no sistema")
    public ResponseEntity<FormaPagamentoResponseDTO> create(@Valid @RequestBody FormaPagamentoRequestDTO request) {
        FormaPagamentoResponseDTO response = formaPagamentoService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Listar formas de pagamento", description = "Lista todas as formas de pagamento cadastradas")
    public ResponseEntity<List<FormaPagamentoResponseDTO>> findAll() {
        List<FormaPagamentoResponseDTO> formasPagamento = formaPagamentoService.findAll();
        return ResponseEntity.ok(formasPagamento);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Buscar forma de pagamento por ID", description = "Retorna os detalhes de uma forma de pagamento específica")
    public ResponseEntity<FormaPagamentoResponseDTO> findById(@PathVariable Long id) {
        FormaPagamentoResponseDTO formaPagamento = formaPagamentoService.findById(id);
        return ResponseEntity.ok(formaPagamento);
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Atualizar forma de pagamento", description = "Atualiza os dados de uma forma de pagamento existente")
    public ResponseEntity<FormaPagamentoResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody FormaPagamentoUpdateDTO request) {
        FormaPagamentoResponseDTO response = formaPagamentoService.update(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Remover forma de pagamento", description = "Remove uma forma de pagamento do sistema")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        formaPagamentoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
