package br.eti.erley.gestaoclubes.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConfiguracaoMensalResponseDTO {

    private Long id;
    private LocalDate periodoReferencia;
    private BigDecimal valorMensaProf;
    private BigDecimal valorMensaServ;
    private BigDecimal valorMensaDependente;
    private BigDecimal valorTotalEsperadoMes;
    private Integer codigoConvenioTarifa;
    private Integer numeroSequencialControle;
    private String urlBalanceteDocumento;
}
