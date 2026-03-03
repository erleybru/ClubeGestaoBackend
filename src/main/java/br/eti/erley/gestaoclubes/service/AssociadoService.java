package br.eti.erley.gestaoclubes.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.eti.erley.gestaoclubes.dto.AssociadoRequestDTO;
import br.eti.erley.gestaoclubes.dto.AssociadoResponseDTO;
import br.eti.erley.gestaoclubes.dto.AssociadoUpdateDTO;
import br.eti.erley.gestaoclubes.entity.Associado;
import br.eti.erley.gestaoclubes.entity.Banco;
import br.eti.erley.gestaoclubes.entity.CategoriaAssociado;
import br.eti.erley.gestaoclubes.entity.FormaPagamento;
import br.eti.erley.gestaoclubes.entity.LocalTrabalho;
import br.eti.erley.gestaoclubes.entity.Pessoa;
import br.eti.erley.gestaoclubes.exception.ResourceNotFoundException;
import br.eti.erley.gestaoclubes.repository.AssociadoRepository;
import br.eti.erley.gestaoclubes.repository.BancoRepository;
import br.eti.erley.gestaoclubes.repository.FormaPagamentoRepository;
import br.eti.erley.gestaoclubes.repository.LocalTrabalhoRepository;
import br.eti.erley.gestaoclubes.repository.PessoaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AssociadoService {

    private final AssociadoRepository associadoRepository;
    private final PessoaRepository pessoaRepository;
    private final LocalTrabalhoRepository localTrabalhoRepository;
    private final FormaPagamentoRepository formaPagamentoRepository;
    private final BancoRepository bancoRepository;

    @Transactional
    public AssociadoResponseDTO create(AssociadoRequestDTO dto) {
        log.info("Criando associado para pessoa ID: {}", dto.getPessoaId());

        Pessoa pessoa = pessoaRepository.findById(dto.getPessoaId())
                .orElseThrow(() -> new ResourceNotFoundException("Pessoa nao encontrada com ID: " + dto.getPessoaId()));

        Associado associado = new Associado();
        associado.setPessoa(pessoa);

        if (dto.getTitularId() != null) {
            Associado titular = associadoRepository.findById(dto.getTitularId())
                    .orElseThrow(() -> new ResourceNotFoundException("Titular nao encontrado com ID: " + dto.getTitularId()));
            associado.setTitular(titular);
        }

        if (dto.getCategoria() != null) {
            try {
                associado.setCategoria(CategoriaAssociado.valueOf(dto.getCategoria()));
            } catch (IllegalArgumentException _) {
                throw new ResourceNotFoundException("Categoria invalida: " + dto.getCategoria());
            }
        }

        associado.setIsAtivo(dto.getIsAtivo() == null ? Boolean.TRUE : dto.getIsAtivo());
        associado.setIsEntoCobranca(dto.getIsEntoCobranca() == null ? Boolean.FALSE : dto.getIsEntoCobranca());
        associado.setInadimplente(dto.getInadimplente() == null ? Boolean.FALSE : dto.getInadimplente());
        associado.setAposentado(dto.getAposentado() == null ? Boolean.FALSE : dto.getAposentado());
        
        if (dto.getLocalTrabalhoId() != null) {
            LocalTrabalho localTrabalho = localTrabalhoRepository.findById(dto.getLocalTrabalhoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Local de trabalho nao encontrado com ID: " + dto.getLocalTrabalhoId()));
            associado.setLocalTrabalho(localTrabalho);
        }
        
        if (dto.getFormaPagamentoId() != null) {
            FormaPagamento formaPagamento = formaPagamentoRepository.findById(dto.getFormaPagamentoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Forma de pagamento nao encontrada com ID: " + dto.getFormaPagamentoId()));
            associado.setFormaPagamento(formaPagamento);
        }
        
        if (dto.getDiaPagamento() != null) {
            associado.setDiaPagamento(dto.getDiaPagamento());
        }
        
        if (dto.getBancoId() != null) {
            Banco banco = bancoRepository.findById(dto.getBancoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Banco nao encontrado com ID: " + dto.getBancoId()));
            associado.setBanco(banco);
        }
        
        if (dto.getAgencia() != null && !dto.getAgencia().isBlank()) {
            associado.setAgencia(dto.getAgencia());
        }
        if (dto.getDigitoAgencia() != null && !dto.getDigitoAgencia().isBlank()) {
            associado.setDigitoAgencia(dto.getDigitoAgencia());
        }
        if (dto.getContaCorrente() != null && !dto.getContaCorrente().isBlank()) {
            associado.setContaCorrente(dto.getContaCorrente());
        }

        associado = associadoRepository.save(associado);
        return mapToResponseDTO(associado);
    }

    @Transactional(readOnly = true)
    public List<AssociadoResponseDTO> findAll() {
        return associadoRepository.findAll().stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public AssociadoResponseDTO findById(Long id) {
        Associado associado = associadoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Associado nao encontrado com ID: " + id));
        return mapToResponseDTO(associado);
    }

    @Transactional
    public AssociadoResponseDTO update(Long id, AssociadoUpdateDTO dto) {
        Associado associado = associadoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Associado nao encontrado com ID: " + id));

        if (dto.getPessoaId() != null) {
            Pessoa pessoa = pessoaRepository.findById(dto.getPessoaId())
                    .orElseThrow(() -> new ResourceNotFoundException("Pessoa nao encontrada com ID: " + dto.getPessoaId()));
            associado.setPessoa(pessoa);
        }

        if (dto.getTitularId() != null) {
            Associado titular = associadoRepository.findById(dto.getTitularId())
                    .orElseThrow(() -> new ResourceNotFoundException("Titular nao encontrado com ID: " + dto.getTitularId()));
            associado.setTitular(titular);
        }

        if (dto.getCategoria() != null) {
            try {
                associado.setCategoria(CategoriaAssociado.valueOf(dto.getCategoria()));
            } catch (IllegalArgumentException _) {
                throw new ResourceNotFoundException("Categoria invalida: " + dto.getCategoria());
            }
        }

        if (dto.getIsAtivo() != null) {
            associado.setIsAtivo(dto.getIsAtivo());
        }
        if (dto.getIsEntoCobranca() != null) {
            associado.setIsEntoCobranca(dto.getIsEntoCobranca());
        }
        if (dto.getInadimplente() != null) {
            associado.setInadimplente(dto.getInadimplente());
        }
        if (dto.getAposentado() != null) {
            associado.setAposentado(dto.getAposentado());
        }
        if (dto.getLocalTrabalhoId() != null) {
            LocalTrabalho localTrabalho = localTrabalhoRepository.findById(dto.getLocalTrabalhoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Local de trabalho nao encontrado com ID: " + dto.getLocalTrabalhoId()));
            associado.setLocalTrabalho(localTrabalho);
        }
        if (dto.getFormaPagamentoId() != null) {
            FormaPagamento formaPagamento = formaPagamentoRepository.findById(dto.getFormaPagamentoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Forma de pagamento nao encontrada com ID: " + dto.getFormaPagamentoId()));
            associado.setFormaPagamento(formaPagamento);
        }
        if (dto.getDiaPagamento() != null) {
            associado.setDiaPagamento(dto.getDiaPagamento());
        }
        if (dto.getBancoId() != null) {
            Banco banco = bancoRepository.findById(dto.getBancoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Banco nao encontrado com ID: " + dto.getBancoId()));
            associado.setBanco(banco);
        }
        if (dto.getAgencia() != null && !dto.getAgencia().isBlank()) {
            associado.setAgencia(dto.getAgencia());
        }
        if (dto.getDigitoAgencia() != null && !dto.getDigitoAgencia().isBlank()) {
            associado.setDigitoAgencia(dto.getDigitoAgencia());
        }
        if (dto.getContaCorrente() != null && !dto.getContaCorrente().isBlank()) {
            associado.setContaCorrente(dto.getContaCorrente());
        }

        associado.setUpdatedAt(LocalDateTime.now());
        associado = associadoRepository.save(associado);
        return mapToResponseDTO(associado);
    }

    @Transactional
    public void delete(Long id) {
        if (!associadoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Associado nao encontrado com ID: " + id);
        }
        associadoRepository.deleteById(id);
    }

    private AssociadoResponseDTO mapToResponseDTO(Associado associado) {
        Long pessoaId = associado.getPessoa() == null ? null : associado.getPessoa().getId();
        Long titularId = associado.getTitular() == null ? null : associado.getTitular().getId();
        String categoria = associado.getCategoria() == null ? null : associado.getCategoria().name();
        Long localTrabalhoId = associado.getLocalTrabalho() == null ? null : associado.getLocalTrabalho().getId();
        Long formaPagamentoId = associado.getFormaPagamento() == null ? null : associado.getFormaPagamento().getId();
        Long bancoId = associado.getBanco() == null ? null : associado.getBanco().getId();

        return AssociadoResponseDTO.builder()
                .id(associado.getId())
                .pessoaId(pessoaId)
                .titularId(titularId)
                .categoria(categoria)
                .isAtivo(associado.getIsAtivo())
                .isEntoCobranca(associado.getIsEntoCobranca())
                .inadimplente(associado.getInadimplente())
                .aposentado(associado.getAposentado())
                .localTrabalhoId(localTrabalhoId)
                .formaPagamentoId(formaPagamentoId)
                .diaPagamento(associado.getDiaPagamento())
                .bancoId(bancoId)
                .agencia(associado.getAgencia())
                .digitoAgencia(associado.getDigitoAgencia())
                .contaCorrente(associado.getContaCorrente())
                .dataInclusao(associado.getDataInclusao())
                .dataDesligamento(associado.getDataDesligamento())
                .motivoDesligamento(associado.getMotivoDesligamento())
                .limiteCredito(associado.getLimiteCredito())
                .updatedAt(associado.getUpdatedAt())
                .build();
    }
}
