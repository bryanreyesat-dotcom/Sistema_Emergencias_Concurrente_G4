package com.iudigital.emergencias.model;

public class Emergencia {
    private String id;
    private TipoGravedad gravedad;
    private Ubicacion ubicacion;
    private long tiempoInicio;

    public Emergencia(String id, TipoGravedad gravedad, Ubicacion ubicacion) {
        this.id = id;
        this.gravedad = gravedad;
        this.ubicacion = ubicacion;
        this.tiempoInicio = System.currentTimeMillis();
    }

    // Algoritmo de Priorización (Clave para la rúbrica)
    public int calcularPrioridad() {
        long tiempoEspera = getTiempoEspera();
        // Gravedad Alta (3) = 30 puntos base
        // Gravedad Baja (1) = 10 puntos base
        int prioridadBase = gravedad.getNivel() * 10;

        // Suma 1 punto de prioridad por cada 30 segundos de espera
        int bonusTiempo = (int) (tiempoEspera / 30000);

        return prioridadBase + bonusTiempo;
    }

    public long getTiempoEspera() {
        return System.currentTimeMillis() - tiempoInicio;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public TipoGravedad getGravedad() { return gravedad; }
    public void setGravedad(TipoGravedad gravedad) { this.gravedad = gravedad; }

    public Ubicacion getUbicacion() { return ubicacion; }
    public void setUbicacion(Ubicacion ubicacion) { this.ubicacion = ubicacion; }

    public long getTiempoInicio() { return tiempoInicio; }
    public void setTiempoInicio(long tiempoInicio) { this.tiempoInicio = tiempoInicio; }

    @Override
    public String toString() {
        return "Emergencia{" +
                "id='" + id + '\'' +
                ", gravedad=" + gravedad +
                ", ubicacion=" + ubicacion +
                ", tiempoEspera=" + getTiempoEspera() + "ms" +
                ", prioridad=" + calcularPrioridad() +
                '}';
    }
}
