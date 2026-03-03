package br.eti.erley.gestaoclubes.entity;

public enum EstadoCivil {
    SOLTEIRO("Solteiro"),
    CASADO("Casado"),
    DIVORCIADO("Divorciado"),
    VIÚVO("Viúvo"),
    SEPARADO("Separado"),
    UNIÃO_ESTÁVEL("União Estável");

    private final String descricao;

    EstadoCivil(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
