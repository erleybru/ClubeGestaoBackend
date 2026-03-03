package br.eti.erley.gestaoclubes.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "pessoas")
@Data // Se não usar Lombok, gere Getters e Setters
public class Pessoa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(unique = true, nullable = false, length = 11)
    private String cpf;

    @Column(length = 20)
    private String rgNumero;

    @Column(length = 10)
    private String rgOrgaoEmissor;

    private LocalDate rgDataEmissao;

    private LocalDate dataNascimento;

    @Column(length = 1)
    private String genero; // M, F, O

    @Enumerated(EnumType.STRING)
    @Column(length = 15)
    private EstadoCivil estadoCivil;

    @Column(length = 100)
    private String endereco;

    @Column(length = 50)
    private String complemento;

    @Column(length = 50)
    private String bairro;

    @Column(length = 50)
    private String cidade;

    @Column(length = 2)
    private String estado;

    @Column(length = 8)
    private String cep;

    private String email;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
