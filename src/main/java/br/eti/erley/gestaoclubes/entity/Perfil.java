package br.eti.erley.gestaoclubes.entity;

public enum Perfil {
    ADMINISTRADOR("ROLE_ADMINISTRADOR"),
    USUARIO("ROLE_USUARIO");

    private final String role;

    Perfil(String role) {
        this.role = role;
    }

    public String getRole() {
        return role;
    }
}
