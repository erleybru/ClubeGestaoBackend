package br.eti.erley.gestaoclubes.entity;

public enum CategoriaAssociado {
    DOCENTE("Docente"),
    TECNICO_ADMINISTRATIVO("Técnico Administrativo"),
    CO_TITULAR("Co-Titular");

    private final String descricao;

    CategoriaAssociado(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
