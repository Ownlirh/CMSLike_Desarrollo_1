package cibertec.pe.model;

import lombok.Getter;

@Getter
public enum Rol {
    MANAGER("Manager"),
    CONTENT_CREATOR_MANAGER("Content Creator Manager"),
    CONTENT_CREATOR("Content Creator");

    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public boolean puedeRevisar() {
        return this != CONTENT_CREATOR;
    }
}
