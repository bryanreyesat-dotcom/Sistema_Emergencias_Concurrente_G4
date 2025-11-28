package com.iudigital.emergencias.core;

import com.iudigital.emergencias.model.Emergencia;
import com.iudigital.emergencias.resources.Ambulancia;
import com.iudigital.emergencias.resources.AmbulancePool;

public class Dispatcher implements Runnable {
    private final ColaEmergencias cola;
    private final AmbulancePool pool;
    private boolean activo = true;

    public Dispatcher(ColaEmergencias cola, AmbulancePool pool) {
        this.cola = cola;
        this.pool = pool;
    }

    @Override
    public void run() {
        System.out.println("📡 Dispatcher INICIADO (Buscando recursos...)");

        while (activo) {
            try {
                // 1. Tomar la emergencia más prioritaria (Bloquea si no hay nada)
                Emergencia emergencia = cola.take();

                System.out.println("👀 Dispatcher evaluando caso: " + emergencia.getId() + " [Gravedad: " + emergencia.getGravedad() + "]");

                // 2. Intentar asignar ambulancia
                Ambulancia ambulancia = null;

                // Bucle de espera activa si no hay recursos (Backpressure)
                while (ambulancia == null && activo) {
                    ambulancia = pool.solicitarAmbulancia();

                    if (ambulancia == null) {
                        System.out.println("⚠️ NO HAY AMBULANCIAS para el caso " + emergencia.getId() + ". Esperando...");
                        try {
                            Thread.sleep(2000); // Esperar 2 seg antes de volver a preguntar
                        } catch (InterruptedException ex) {
                            Thread.currentThread().interrupt();
                        }
                    }
                }

                // 3. Si conseguimos ambulancia, despachar
                if (ambulancia != null) {
                    double distancia = ambulancia.getUbicacionActual().calcularDistancia(emergencia.getUbicacion());
                    System.out.println("🚀 ASIGNADO: Amb-" + ambulancia.getId() + " -> Caso " + emergencia.getId() + " (Distancia: " + String.format("%.2f", distancia) + "km)");


                    final Ambulancia ambFinal = ambulancia;
                    new Thread(() -> ambFinal.atenderEmergencia(emergencia)).start();
                    // ---------------------------------------------------------
                }

            } catch (InterruptedException e) {
                System.out.println("📡 Dispatcher finalizado.");
                activo = false;
            }
        }
    }
}
