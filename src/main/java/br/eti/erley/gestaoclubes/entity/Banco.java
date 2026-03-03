package br.eti.erley.gestaoclubes.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "bancos")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Banco {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, length = 10)
    private String codigoConvenio;

    @Column(nullable = false, length = 3)
    private String codigoBancoFebraban;

    @Column(nullable = false)
    private String agencia;

    @Column(length = 1)
    private String digitoAgencia;

    @Column(nullable = false)
    private String contaCorrente;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal tarifaDebito;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal tarifaCobranca;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
