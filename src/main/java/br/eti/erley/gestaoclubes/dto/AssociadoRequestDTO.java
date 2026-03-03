package br.eti.erley.gestaoclubes.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssociadoRequestDTO {

    @NotNull(message = "Pessoa e obrigatoria")
    private Long pessoaId;

    private Long titularId;

    private String categoria;

    private Boolean isAtivo;

    private Boolean isEntoCobranca;

    private Boolean inadimplente;

    private Boolean aposentado;

    private Long localTrabalhoId;

    private Long formaPagamentoId;

    private Integer diaPagamento;

    private Long bancoId;

    private String agencia;

    private String digitoAgencia;

    private String contaCorrente;

    private LocalDate dataDesligamento;

    private String motivoDesligamento;

    private BigDecimal limiteCredito;
}
