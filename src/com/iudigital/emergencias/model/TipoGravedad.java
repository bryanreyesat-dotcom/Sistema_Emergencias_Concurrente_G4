package com.iudigital.emergencias.model;

public enum TipoGravedad {
    ALTA(3),    // Crítico
    MEDIA(2),   // Grave
    BAJA(1);    // Moderado/Leve

    private final int nivel;

    TipoGravedad(int nivel) {
        this.nivel = nivel;
    }

    public int getNivel() {
        return nivel;
    }
}
