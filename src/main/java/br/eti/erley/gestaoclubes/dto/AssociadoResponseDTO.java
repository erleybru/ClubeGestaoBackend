package br.eti.erley.gestaoclubes.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssociadoResponseDTO {

    private Long id;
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
    private LocalDateTime dataInclusao;
    private LocalDate dataDesligamento;
    private String motivoDesligamento;
    private BigDecimal limiteCredito;
    private LocalDateTime updatedAt;
}
