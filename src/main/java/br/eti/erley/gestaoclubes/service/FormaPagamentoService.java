package br.eti.erley.gestaoclubes.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.eti.erley.gestaoclubes.dto.FormaPagamentoRequestDTO;
import br.eti.erley.gestaoclubes.dto.FormaPagamentoResponseDTO;
import br.eti.erley.gestaoclubes.dto.FormaPagamentoUpdateDTO;
import br.eti.erley.gestaoclubes.entity.FormaPagamento;
import br.eti.erley.gestaoclubes.exception.ResourceNotFoundException;
import br.eti.erley.gestaoclubes.repository.FormaPagamentoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class FormaPagamentoService {

    private final FormaPagamentoRepository formaPagamentoRepository;

    @Transactional
    public FormaPagamentoResponseDTO create(FormaPagamentoRequestDTO dto) {
        log.info("Criando nova forma de pagamento: {}", dto.getDescricao());

        FormaPagamento formaPagamento = FormaPagamento.builder()
                .descricao(dto.getDescricao())
                .build();

        formaPagamento = formaPagamentoRepository.save(formaPagamento);
        log.info("Forma de pagamento criada com sucesso. ID: {}", formaPagamento.getId());

        return mapToResponseDTO(formaPagamento);
    }

    @Transactional(readOnly = true)
    public List<FormaPagamentoResponseDTO> findAll() {
        log.info("Listando todas as formas de pagamento");
        return formaPagamentoRepository.findAll().stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public FormaPagamentoResponseDTO findById(Long id) {
        log.info("Buscando forma de pagamento por ID: {}", id);
        FormaPagamento formaPagamento = formaPagamentoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Forma de pagamento não encontrada com ID: " + id));
        return mapToResponseDTO(formaPagamento);
    }

    @Transactional
    public FormaPagamentoResponseDTO update(Long id, FormaPagamentoUpdateDTO dto) {
        log.info("Atualizando forma de pagamento ID: {}", id);

        FormaPagamento formaPagamento = formaPagamentoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Forma de pagamento não encontrada com ID: " + id));

        if (dto.getDescricao() != null && !dto.getDescricao().isBlank()) {
            formaPagamento.setDescricao(dto.getDescricao());
        }

        formaPagamento = formaPagamentoRepository.save(formaPagamento);
        log.info("Forma de pagamento atualizada com sucesso. ID: {}", id);

        return mapToResponseDTO(formaPagamento);
    }

    @Transactional
    public void delete(Long id) {
        log.info("Removendo forma de pagamento ID: {}", id);

        if (!formaPagamentoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Forma de pagamento não encontrada com ID: " + id);
        }

        formaPagamentoRepository.deleteById(id);
        log.info("Forma de pagamento removida com sucesso. ID: {}", id);
    }

    private FormaPagamentoResponseDTO mapToResponseDTO(FormaPagamento formaPagamento) {
        return FormaPagamentoResponseDTO.builder()
                .id(formaPagamento.getId())
                .descricao(formaPagamento.getDescricao())
                .build();
    }
}
