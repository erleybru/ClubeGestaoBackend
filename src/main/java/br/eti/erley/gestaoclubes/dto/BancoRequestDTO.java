package br.eti.erley.gestaoclubes.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BancoRequestDTO {

    @NotBlank(message = "Nome do banco é obrigatório")
    @Size(max = 100, message = "Nome não pode exceder 100 caracteres")
    private String nome;

    @NotBlank(message = "Código do convênio é obrigatório")
    @Size(min = 10, max = 10, message = "Código do convênio deve ter exatamente 10 caracteres")
    private String codigoConvenio;

    @NotBlank(message = "Código Febraban é obrigatório")
    @Size(min = 3, max = 3, message = "Código Febraban deve ter exatamente 3 caracteres")
    private String codigoBancoFebraban;

    @NotBlank(message = "Agência é obrigatória")
    private String agencia;

    @Size(max = 1, message = "Dígito agência pode ter no máximo 1 caractere")
    private String digitoAgencia;

    @NotBlank(message = "Conta corrente é obrigatória")
    private String contaCorrente;

    @NotNull(message = "Tarifa de débito é obrigatória")
    private BigDecimal tarifaDebito;

    @NotNull(message = "Tarifa de cobrança é obrigatória")
    private BigDecimal tarifaCobranca;
}
