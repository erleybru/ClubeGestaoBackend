package br.eti.erley.gestaoclubes.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.eti.erley.gestaoclubes.dto.ConfiguracaoMensalRequestDTO;
import br.eti.erley.gestaoclubes.dto.ConfiguracaoMensalResponseDTO;
import br.eti.erley.gestaoclubes.dto.ConfiguracaoMensalUpdateDTO;
import br.eti.erley.gestaoclubes.service.ConfiguracaoMensalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/configuracoes-mensais")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Configuracoes Mensais", description = "Acesso para ADMINISTRADOR e USUARIO")
public class ConfiguracaoMensalController {

    private final ConfiguracaoMensalService configuracaoMensalService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','USUARIO')")
    @Operation(summary = "Criar configuracao mensal", description = "Cria uma configuracao mensal para um periodo")
    public ResponseEntity<ConfiguracaoMensalResponseDTO> create(@Valid @RequestBody ConfiguracaoMensalRequestDTO request) {
        ConfiguracaoMensalResponseDTO response = configuracaoMensalService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{id}/next")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','USUARIO')")
    @Operation(summary = "Criar proximo periodo", description = "Cria o proximo periodo a partir de uma configuracao existente")
    public ResponseEntity<ConfiguracaoMensalResponseDTO> createNext(@PathVariable Long id) {
        ConfiguracaoMensalResponseDTO response = configuracaoMensalService.createNext(id);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','USUARIO')")
    @Operation(summary = "Listar configuracoes mensais", description = "Lista todas as configuracoes mensais")
    public ResponseEntity<List<ConfiguracaoMensalResponseDTO>> findAll() {
        List<ConfiguracaoMensalResponseDTO> response = configuracaoMensalService.findAll();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/atual")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','USUARIO')")
    @Operation(summary = "Buscar configuracao mensal atual", description = "Retorna a configuracao do ultimo periodo existente")
    public ResponseEntity<ConfiguracaoMensalResponseDTO> findCurrent() {
        ConfiguracaoMensalResponseDTO response = configuracaoMensalService.findCurrent();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','USUARIO')")
    @Operation(summary = "Buscar configuracao mensal", description = "Retorna uma configuracao mensal por ID")
    public ResponseEntity<ConfiguracaoMensalResponseDTO> findById(@PathVariable Long id) {
        ConfiguracaoMensalResponseDTO response = configuracaoMensalService.findById(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','USUARIO')")
    @Operation(summary = "Atualizar configuracao mensal", description = "Atualiza os demais dados da configuracao mensal")
    public ResponseEntity<ConfiguracaoMensalResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody ConfiguracaoMensalUpdateDTO request) {
        ConfiguracaoMensalResponseDTO response = configuracaoMensalService.update(id, request);
        return ResponseEntity.ok(response);
    }
}
