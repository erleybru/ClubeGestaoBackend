package br.eti.erley.gestaoclubes.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.eti.erley.gestaoclubes.dto.ConfiguracaoMensalRequestDTO;
import br.eti.erley.gestaoclubes.dto.ConfiguracaoMensalResponseDTO;
import br.eti.erley.gestaoclubes.dto.ConfiguracaoMensalUpdateDTO;
import br.eti.erley.gestaoclubes.entity.ConfiguracaoMensal;
import br.eti.erley.gestaoclubes.exception.DuplicateResourceException;
import br.eti.erley.gestaoclubes.exception.ResourceNotFoundException;
import br.eti.erley.gestaoclubes.repository.ConfiguracaoMensalRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConfiguracaoMensalService {

    private final ConfiguracaoMensalRepository configuracaoMensalRepository;

    @Transactional
    public ConfiguracaoMensalResponseDTO create(ConfiguracaoMensalRequestDTO dto) {
        log.info("Criando configuracao mensal para periodo: {}", dto.getPeriodoReferencia());

        if (configuracaoMensalRepository.existsByPeriodoReferencia(dto.getPeriodoReferencia())) {
            throw new DuplicateResourceException("Periodo de referencia ja cadastrado: " + dto.getPeriodoReferencia());
        }

        ConfiguracaoMensal configuracao = new ConfiguracaoMensal();
        configuracao.setPeriodoReferencia(dto.getPeriodoReferencia());
        configuracao.setValorMensaProf(dto.getValorMensaProf());
        configuracao.setValorMensaServ(dto.getValorMensaServ());
        configuracao.setValorMensaDependente(dto.getValorMensaDependente());
        configuracao.setValorTotalEsperadoMes(dto.getValorTotalEsperadoMes());
        configuracao.setCodigoConvenioTarifa(dto.getCodigoConvenioTarifa());
        configuracao.setNumeroSequencialControle(dto.getNumeroSequencialControle());
        configuracao.setUrlBalanceteDocumento(dto.getUrlBalanceteDocumento());

        configuracao = configuracaoMensalRepository.save(configuracao);
        return mapToResponseDTO(configuracao);
    }

    @Transactional(readOnly = true)
    public List<ConfiguracaoMensalResponseDTO> findAll() {
        return configuracaoMensalRepository.findAll().stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ConfiguracaoMensalResponseDTO findById(Long id) {
        ConfiguracaoMensal configuracao = configuracaoMensalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Configuracao mensal nao encontrada com ID: " + id));
        return mapToResponseDTO(configuracao);
    }

    @Transactional(readOnly = true)
    public ConfiguracaoMensalResponseDTO findCurrent() {
        ConfiguracaoMensal configuracao = configuracaoMensalRepository.findTopByOrderByPeriodoReferenciaDesc();
        if (configuracao == null) {
            throw new ResourceNotFoundException("Configuracao mensal nao encontrada");
        }
        return mapToResponseDTO(configuracao);
    }

    @Transactional
    public ConfiguracaoMensalResponseDTO update(Long id, ConfiguracaoMensalUpdateDTO dto) {
        ConfiguracaoMensal configuracao = configuracaoMensalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Configuracao mensal nao encontrada com ID: " + id));

        if (dto.getValorMensaProf() != null) {
            configuracao.setValorMensaProf(dto.getValorMensaProf());
        }
        if (dto.getValorMensaServ() != null) {
            configuracao.setValorMensaServ(dto.getValorMensaServ());
        }
        if (dto.getValorMensaDependente() != null) {
            configuracao.setValorMensaDependente(dto.getValorMensaDependente());
        }
        if (dto.getValorTotalEsperadoMes() != null) {
            configuracao.setValorTotalEsperadoMes(dto.getValorTotalEsperadoMes());
        }
        if (dto.getCodigoConvenioTarifa() != null) {
            configuracao.setCodigoConvenioTarifa(dto.getCodigoConvenioTarifa());
        }
        if (dto.getNumeroSequencialControle() != null) {
            configuracao.setNumeroSequencialControle(dto.getNumeroSequencialControle());
        }
        if (dto.getUrlBalanceteDocumento() != null) {
            configuracao.setUrlBalanceteDocumento(dto.getUrlBalanceteDocumento());
        }

        configuracao = configuracaoMensalRepository.save(configuracao);
        return mapToResponseDTO(configuracao);
    }

    @Transactional
    public ConfiguracaoMensalResponseDTO createNext(Long id) {
        ConfiguracaoMensal atual = configuracaoMensalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Configuracao mensal nao encontrada com ID: " + id));

        LocalDate proximoPeriodo = atual.getPeriodoReferencia().withDayOfMonth(1).plusMonths(1);

        if (configuracaoMensalRepository.existsByPeriodoReferencia(proximoPeriodo)) {
            throw new DuplicateResourceException("Periodo de referencia ja cadastrado: " + proximoPeriodo);
        }

        ConfiguracaoMensal nova = new ConfiguracaoMensal();
        nova.setPeriodoReferencia(proximoPeriodo);
        nova.setValorMensaProf(atual.getValorMensaProf());
        nova.setValorMensaServ(atual.getValorMensaServ());
        nova.setValorMensaDependente(atual.getValorMensaDependente());
        nova.setValorTotalEsperadoMes(atual.getValorTotalEsperadoMes());
        nova.setCodigoConvenioTarifa(atual.getCodigoConvenioTarifa());
        nova.setNumeroSequencialControle(atual.getNumeroSequencialControle());
        nova.setUrlBalanceteDocumento(atual.getUrlBalanceteDocumento());

        nova = configuracaoMensalRepository.save(nova);
        return mapToResponseDTO(nova);
    }

    private ConfiguracaoMensalResponseDTO mapToResponseDTO(ConfiguracaoMensal configuracao) {
        return ConfiguracaoMensalResponseDTO.builder()
                .id(configuracao.getId())
                .periodoReferencia(configuracao.getPeriodoReferencia())
                .valorMensaProf(configuracao.getValorMensaProf())
                .valorMensaServ(configuracao.getValorMensaServ())
                .valorMensaDependente(configuracao.getValorMensaDependente())
                .valorTotalEsperadoMes(configuracao.getValorTotalEsperadoMes())
                .codigoConvenioTarifa(configuracao.getCodigoConvenioTarifa())
                .numeroSequencialControle(configuracao.getNumeroSequencialControle())
                .urlBalanceteDocumento(configuracao.getUrlBalanceteDocumento())
                .build();
    }
}
