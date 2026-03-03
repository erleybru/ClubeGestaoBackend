package br.eti.erley.gestaoclubes.dto;

import java.time.LocalDate;

import br.eti.erley.gestaoclubes.entity.EstadoCivil;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PessoaRequestDTO {

    @NotBlank(message = "Nome e obrigatorio")
    @Size(max = 100, message = "Nome deve ter no maximo 100 caracteres")
    private String nome;

    @NotBlank(message = "CPF e obrigatorio")
    @Size(min = 11, max = 11, message = "CPF deve ter 11 caracteres")
    private String cpf;

    @Size(max = 20, message = "RG deve ter no maximo 20 caracteres")
    private String rgNumero;

    @Size(max = 10, message = "Orgao emissor deve ter no maximo 10 caracteres")
    private String rgOrgaoEmissor;

    private LocalDate rgDataEmissao;
    private LocalDate dataNascimento;

    @Size(max = 1, message = "Genero deve ter 1 caractere")
    private String genero;

    private EstadoCivil estadoCivil;

    @Size(max = 100, message = "Endereco deve ter no maximo 100 caracteres")
    private String endereco;

    @Size(max = 50, message = "Complemento deve ter no maximo 50 caracteres")
    private String complemento;

    @Size(max = 50, message = "Bairro deve ter no maximo 50 caracteres")
    private String bairro;

    @Size(max = 50, message = "Cidade deve ter no maximo 50 caracteres")
    private String cidade;

    @Size(max = 2, message = "Estado deve ter 2 caracteres")
    private String estado;

    @Size(max = 8, message = "CEP deve ter 8 caracteres")
    private String cep;

    @Size(max = 255, message = "Email deve ter no maximo 255 caracteres")
    private String email;
}
