package br.eti.erley.gestaoclubes.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "configuracoes_mensais")
@Data
public class ConfiguracaoMensal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private LocalDate periodoReferencia;

    @Column(name = "valor_mensalidade_docente", precision = 10, scale = 2)
    private BigDecimal valorMensaProf;

    @Column(name = "valor_mensalidade_tecnico", precision = 10, scale = 2)
    private BigDecimal valorMensaServ;

    @Column(name = "valor_mensalidade_dependente", precision = 10, scale = 2)
    private BigDecimal valorMensaDependente;

    private BigDecimal valorTotalEsperadoMes;

    private Integer codigoConvenioTarifa;

    private Integer numeroSequencialControle;

    @Column(length = 255)
    private String urlBalanceteDocumento;
}