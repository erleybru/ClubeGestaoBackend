package br.eti.erley.gestaoclubes.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.eti.erley.gestaoclubes.dto.PessoaRequestDTO;
import br.eti.erley.gestaoclubes.dto.PessoaResponseDTO;
import br.eti.erley.gestaoclubes.dto.PessoaUpdateDTO;
import br.eti.erley.gestaoclubes.entity.Pessoa;
import br.eti.erley.gestaoclubes.exception.DuplicateResourceException;
import br.eti.erley.gestaoclubes.exception.ResourceNotFoundException;
import br.eti.erley.gestaoclubes.repository.PessoaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class PessoaService {

    private final PessoaRepository pessoaRepository;

    @Transactional
    public PessoaResponseDTO create(PessoaRequestDTO dto) {
        log.info("Criando pessoa com CPF: {}", dto.getCpf());

        if (pessoaRepository.existsByCpf(dto.getCpf())) {
            throw new DuplicateResourceException("CPF ja cadastrado: " + dto.getCpf());
        }

        Pessoa pessoa = new Pessoa();
        pessoa.setNome(dto.getNome());
        pessoa.setCpf(dto.getCpf());
        pessoa.setRgNumero(dto.getRgNumero());
        pessoa.setRgOrgaoEmissor(dto.getRgOrgaoEmissor());
        pessoa.setRgDataEmissao(dto.getRgDataEmissao());
        pessoa.setDataNascimento(dto.getDataNascimento());
        pessoa.setGenero(dto.getGenero());
        pessoa.setEstadoCivil(dto.getEstadoCivil());
        pessoa.setEndereco(dto.getEndereco());
        pessoa.setComplemento(dto.getComplemento());
        pessoa.setBairro(dto.getBairro());
        pessoa.setCidade(dto.getCidade());
        pessoa.setEstado(dto.getEstado());
        pessoa.setCep(dto.getCep());
        pessoa.setEmail(dto.getEmail());
        pessoa.setCreatedAt(LocalDateTime.now());
        pessoa.setUpdatedAt(LocalDateTime.now());

        pessoa = pessoaRepository.save(pessoa);
        return mapToResponseDTO(pessoa);
    }

    @Transactional(readOnly = true)
    public List<PessoaResponseDTO> findAll() {
        return pessoaRepository.findAll().stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PessoaResponseDTO findById(Long id) {
        Pessoa pessoa = pessoaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pessoa nao encontrada com ID: " + id));
        return mapToResponseDTO(pessoa);
    }

    @Transactional
    public PessoaResponseDTO update(Long id, PessoaUpdateDTO dto) {
        Pessoa pessoa = pessoaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pessoa nao encontrada com ID: " + id));

        if (dto.getCpf() != null && !dto.getCpf().isBlank()) {
            if (pessoaRepository.existsByCpf(dto.getCpf()) && !dto.getCpf().equals(pessoa.getCpf())) {
                throw new DuplicateResourceException("CPF ja cadastrado: " + dto.getCpf());
            }
            pessoa.setCpf(dto.getCpf());
        }
        if (dto.getNome() != null && !dto.getNome().isBlank()) {
            pessoa.setNome(dto.getNome());
        }
        if (dto.getRgNumero() != null) {
            pessoa.setRgNumero(dto.getRgNumero());
        }
        if (dto.getRgOrgaoEmissor() != null) {
            pessoa.setRgOrgaoEmissor(dto.getRgOrgaoEmissor());
        }
        if (dto.getRgDataEmissao() != null) {
            pessoa.setRgDataEmissao(dto.getRgDataEmissao());
        }
        if (dto.getDataNascimento() != null) {
            pessoa.setDataNascimento(dto.getDataNascimento());
        }
        if (dto.getGenero() != null) {
            pessoa.setGenero(dto.getGenero());
        }
        if (dto.getEstadoCivil() != null) {
            pessoa.setEstadoCivil(dto.getEstadoCivil());
        }
        if (dto.getEndereco() != null) {
            pessoa.setEndereco(dto.getEndereco());
        }
        if (dto.getComplemento() != null) {
            pessoa.setComplemento(dto.getComplemento());
        }
        if (dto.getBairro() != null) {
            pessoa.setBairro(dto.getBairro());
        }
        if (dto.getCidade() != null) {
            pessoa.setCidade(dto.getCidade());
        }
        if (dto.getEstado() != null) {
            pessoa.setEstado(dto.getEstado());
        }
        if (dto.getCep() != null) {
            pessoa.setCep(dto.getCep());
        }
        if (dto.getEmail() != null) {
            pessoa.setEmail(dto.getEmail());
        }

        pessoa.setUpdatedAt(LocalDateTime.now());
        pessoa = pessoaRepository.save(pessoa);
        return mapToResponseDTO(pessoa);
    }

    @Transactional
    public void delete(Long id) {
        if (!pessoaRepository.existsById(id)) {
            throw new ResourceNotFoundException("Pessoa nao encontrada com ID: " + id);
        }
        pessoaRepository.deleteById(id);
    }

    private PessoaResponseDTO mapToResponseDTO(Pessoa pessoa) {
        return PessoaResponseDTO.builder()
                .id(pessoa.getId())
                .nome(pessoa.getNome())
                .cpf(pessoa.getCpf())
                .rgNumero(pessoa.getRgNumero())
                .rgOrgaoEmissor(pessoa.getRgOrgaoEmissor())
                .rgDataEmissao(pessoa.getRgDataEmissao())
                .dataNascimento(pessoa.getDataNascimento())
                .genero(pessoa.getGenero())
                .estadoCivil(pessoa.getEstadoCivil())
                .endereco(pessoa.getEndereco())
                .complemento(pessoa.getComplemento())
                .bairro(pessoa.getBairro())
                .cidade(pessoa.getCidade())
                .estado(pessoa.getEstado())
                .cep(pessoa.getCep())
                .email(pessoa.getEmail())
                .createdAt(pessoa.getCreatedAt())
                .updatedAt(pessoa.getUpdatedAt())
                .build();
    }
}
