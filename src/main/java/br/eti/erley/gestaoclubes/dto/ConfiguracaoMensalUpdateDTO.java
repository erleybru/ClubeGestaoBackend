package br.eti.erley.gestaoclubes.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConfiguracaoMensalUpdateDTO {

    private BigDecimal valorMensaProf;
    private BigDecimal valorMensaServ;
    private BigDecimal valorMensaDependente;
    private BigDecimal valorTotalEsperadoMes;
    private Integer codigoConvenioTarifa;
    private Integer numeroSequencialControle;
    private String urlBalanceteDocumento;
}
