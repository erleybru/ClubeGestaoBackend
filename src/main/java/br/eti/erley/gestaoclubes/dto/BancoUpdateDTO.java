package br.eti.erley.gestaoclubes.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BancoUpdateDTO {

    @Size(max = 100, message = "Nome não pode exceder 100 caracteres")
    private String nome;

    @Size(min = 1, max = 10, message = "Código do convênio deve ter entre 1 e 10 caracteres")
    private String codigoConvenio;

    @Size(min = 1, max = 3, message = "Código Febraban deve ter entre 1 e 3 caracteres")
    private String codigoBancoFebraban;

    private String agencia;

    @Size(max = 1, message = "Dígito agência pode ter no máximo 1 caractere")
    private String digitoAgencia;

    private String contaCorrente;

    private BigDecimal tarifaDebito;

    private BigDecimal tarifaCobranca;
}
