package com.iudigital.emergencias.resources;

import com.iudigital.emergencias.model.Emergencia;
import com.iudigital.emergencias.model.Ubicacion;

public class Ambulancia implements Runnable {
    private int id;
    private Ubicacion ubicacionActual;
    private boolean disponible;

    // VARIABLES NUEVAS PARA LA GRÁFICA
    private long tiempoInicio;   // Cuándo salió
    private long tiempoTotal;    // Cuánto debe tardar
    private String accionActual; // Qué está haciendo ("Viajando a...", "Regresando")

    public Ambulancia(int id, Ubicacion ubicacionInicial) {
        this.id = id;
        this.ubicacionActual = ubicacionInicial;
        this.disponible = true;
        this.accionActual = "EN BASE";
    }

    public void atenderEmergencia(Emergencia emergencia) {
        this.disponible = false;

        try {
            double distancia = this.ubicacionActual.calcularDistancia(emergencia.getUbicacion());

            // 1. VIAJE DE IDA
            long tiempoViaje = (long) (distancia * 100);
            long tiempoAtencion = 3000;

            // Configurar datos para la gráfica
            this.tiempoInicio = System.currentTimeMillis();
            this.tiempoTotal = tiempoViaje + tiempoAtencion;
            this.accionActual = "Atendiendo " + emergencia.getId();

            System.out.println("🚑 Ambulancia " + id + " viaja a emergencia " + emergencia.getId() + " (" + (tiempoTotal/1000) + "s)");

            // Simular el tiempo real
            Thread.sleep(tiempoTotal);

            // Actualizar ubicación
            this.ubicacionActual = emergencia.getUbicacion();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            this.disponible = true;
            this.accionActual = "DISPONIBLE";
            this.tiempoTotal = 0; // Reset

            System.out.println("✅ Ambulancia " + id + " finalizó y está libre.");
            AmbulancePool.getInstancia().liberarAmbulancia(this);
        }
    }

    // --- MÉTODO MATEMÁTICO PARA LA BARRA DE PROGRESO ---
    public int getPorcentajeProgreso() {
        if (disponible || tiempoTotal == 0) return 0;

        long tiempoTranscurrido = System.currentTimeMillis() - tiempoInicio;
        int porcentaje = (int) ((tiempoTranscurrido * 100) / tiempoTotal);

        return Math.min(100, porcentaje); // Que no pase de 100%
    }

    public String getAccionActual() { return accionActual; }

    @Override
    public void run() {}

    public int getId() { return id; }
    public boolean isDisponible() { return disponible; }
    public Ubicacion getUbicacionActual() { return ubicacionActual; }
}