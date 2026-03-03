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
public class ConfiguracaoMensalRequestDTO {

    @NotNull(message = "Periodo de referencia e obrigatorio")
    private LocalDate periodoReferencia;

    private BigDecimal valorMensaProf;
    private BigDecimal valorMensaServ;
    private BigDecimal valorMensaDependente;
    private BigDecimal valorTotalEsperadoMes;
    private Integer codigoConvenioTarifa;
    private Integer numeroSequencialControle;
    private String urlBalanceteDocumento;
}
