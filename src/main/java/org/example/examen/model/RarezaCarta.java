package org.example.examen.model;

public enum RarezaCarta {
    comun(0.05),
    rara(0.15),
    epica(0.30),
    legendaria(0.5);

    private final double porcentajeExtra;

    RarezaCarta(double porcentajeExtra) {
        this.porcentajeExtra = porcentajeExtra;
    }

    public double getPorcentajeExtra() {
        return porcentajeExtra;
    }
}
