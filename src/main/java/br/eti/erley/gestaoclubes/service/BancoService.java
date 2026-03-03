package br.eti.erley.gestaoclubes.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.eti.erley.gestaoclubes.dto.BancoRequestDTO;
import br.eti.erley.gestaoclubes.dto.BancoResponseDTO;
import br.eti.erley.gestaoclubes.dto.BancoUpdateDTO;
import br.eti.erley.gestaoclubes.entity.Banco;
import br.eti.erley.gestaoclubes.exception.ResourceNotFoundException;
import br.eti.erley.gestaoclubes.repository.BancoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class BancoService {

    private final BancoRepository bancoRepository;

    @Transactional
    public BancoResponseDTO create(BancoRequestDTO dto) {
        log.info("Criando novo banco: {}", dto.getNome());

        Banco banco = Banco.builder()
                .nome(dto.getNome())
                .codigoConvenio(dto.getCodigoConvenio())
                .codigoBancoFebraban(dto.getCodigoBancoFebraban())
                .agencia(dto.getAgencia())
                .digitoAgencia(dto.getDigitoAgencia())
                .contaCorrente(dto.getContaCorrente())
                .tarifaDebito(dto.getTarifaDebito())
                .tarifaCobranca(dto.getTarifaCobranca())
                .build();

        banco = bancoRepository.save(banco);
        log.info("Banco criado com sucesso. ID: {}", banco.getId());

        return mapToResponseDTO(banco);
    }

    @Transactional(readOnly = true)
    public List<BancoResponseDTO> findAll() {
        log.info("Listando todos os bancos");
        return bancoRepository.findAll().stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BancoResponseDTO findById(Long id) {
        log.info("Buscando banco por ID: {}", id);
        Banco banco = bancoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Banco não encontrado com ID: " + id));
        return mapToResponseDTO(banco);
    }

    @Transactional
    public BancoResponseDTO update(Long id, BancoUpdateDTO dto) {
        log.info("Atualizando banco ID: {}", id);

        Banco banco = bancoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Banco não encontrado com ID: " + id));

        if (dto.getNome() != null && !dto.getNome().isBlank()) {
            banco.setNome(dto.getNome());
        }

        if (dto.getCodigoConvenio() != null && !dto.getCodigoConvenio().isBlank()) {
            banco.setCodigoConvenio(dto.getCodigoConvenio());
        }

        if (dto.getCodigoBancoFebraban() != null && !dto.getCodigoBancoFebraban().isBlank()) {
            banco.setCodigoBancoFebraban(dto.getCodigoBancoFebraban());
        }

        if (dto.getAgencia() != null && !dto.getAgencia().isBlank()) {
            banco.setAgencia(dto.getAgencia());
        }

        if (dto.getDigitoAgencia() != null && !dto.getDigitoAgencia().isBlank()) {
            banco.setDigitoAgencia(dto.getDigitoAgencia());
        }

        if (dto.getContaCorrente() != null && !dto.getContaCorrente().isBlank()) {
            banco.setContaCorrente(dto.getContaCorrente());
        }

        if (dto.getTarifaDebito() != null) {
            banco.setTarifaDebito(dto.getTarifaDebito());
        }

        if (dto.getTarifaCobranca() != null) {
            banco.setTarifaCobranca(dto.getTarifaCobranca());
        }

        banco = bancoRepository.save(banco);
        log.info("Banco atualizado com sucesso. ID: {}", id);

        return mapToResponseDTO(banco);
    }

    @Transactional
    public void delete(Long id) {
        log.info("Removendo banco ID: {}", id);

        if (!bancoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Banco não encontrado com ID: " + id);
        }

        bancoRepository.deleteById(id);
        log.info("Banco removido com sucesso. ID: {}", id);
    }

    private BancoResponseDTO mapToResponseDTO(Banco banco) {
        return BancoResponseDTO.builder()
                .id(banco.getId())
                .nome(banco.getNome())
                .codigoConvenio(banco.getCodigoConvenio())
                .codigoBancoFebraban(banco.getCodigoBancoFebraban())
                .agencia(banco.getAgencia())
                .digitoAgencia(banco.getDigitoAgencia())
                .contaCorrente(banco.getContaCorrente())
                .tarifaDebito(banco.getTarifaDebito())
                .tarifaCobranca(banco.getTarifaCobranca())
                .createdAt(banco.getCreatedAt())
                .updatedAt(banco.getUpdatedAt())
                .build();
    }
}
