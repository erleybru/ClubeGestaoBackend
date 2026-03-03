package br.eti.erley.gestaoclubes.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Entity
@Table(name = "associados")
@Data
public class Associado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "pessoa_id", referencedColumnName = "id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Pessoa pessoa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "titular_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Associado titular; // Se for NULL, é o titular

    @OneToMany(mappedBy = "titular")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Associado> dependentes;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private CategoriaAssociado categoria;

    private Boolean isAtivo = true;

    private Boolean isEntoCobranca = false;

    private Boolean inadimplente = false;

    private Boolean aposentado = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "local_trabalho_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private LocalTrabalho localTrabalho;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "forma_pagamento_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private FormaPagamento formaPagamento;

    @Column(name = "dia_pagamento")
    private Integer diaPagamento;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "banco_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Banco banco;

    @Column(length = 20)
    private String agencia;

    @Column(length = 1)
    private String digitoAgencia;

    @Column(length = 30)
    private String contaCorrente;

    private LocalDateTime dataInclusao;

    private LocalDate dataDesligamento;

    @Column(columnDefinition = "TEXT")
    private String motivoDesligamento;

    private BigDecimal limiteCredito;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
