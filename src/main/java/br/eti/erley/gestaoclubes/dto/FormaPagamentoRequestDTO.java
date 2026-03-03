package br.eti.erley.gestaoclubes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FormaPagamentoRequestDTO {

    @NotBlank(message = "Descrição é obrigatória")
    @Size(max = 25, message = "Descrição não pode exceder 25 caracteres")
    private String descricao;
}
