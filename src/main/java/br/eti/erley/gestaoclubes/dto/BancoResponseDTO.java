package br.eti.erley.gestaoclubes.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BancoResponseDTO {

    private Long id;
    private String nome;
    private String codigoConvenio;
    private String codigoBancoFebraban;
    private String agencia;
    private String digitoAgencia;
    private String contaCorrente;
    private BigDecimal tarifaDebito;
    private BigDecimal tarifaCobranca;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
