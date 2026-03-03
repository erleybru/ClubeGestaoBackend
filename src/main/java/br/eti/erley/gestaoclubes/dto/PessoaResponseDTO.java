package br.eti.erley.gestaoclubes.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import br.eti.erley.gestaoclubes.entity.EstadoCivil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PessoaResponseDTO {

    private Long id;
    private String nome;
    private String cpf;
    private String rgNumero;
    private String rgOrgaoEmissor;
    private LocalDate rgDataEmissao;
    private LocalDate dataNascimento;
    private String genero;
    private EstadoCivil estadoCivil;
    private String endereco;
    private String complemento;
    private String bairro;
    private String cidade;
    private String estado;
    private String cep;
    private String email;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
