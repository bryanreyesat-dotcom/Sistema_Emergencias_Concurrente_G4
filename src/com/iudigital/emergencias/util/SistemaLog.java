package com.iudigital.emergencias.util;

import com.iudigital.emergencias.core.ColaEmergencias;
import com.iudigital.emergencias.resources.AmbulancePool;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SistemaLog implements Runnable {
    private final ColaEmergencias cola;
    private final AmbulancePool pool;
    private boolean activo = true;

    public SistemaLog(ColaEmergencias cola, AmbulancePool pool) {
        this.cola = cola;
        this.pool = pool;
    }

    @Override
    public void run() {
        System.out.println("📊 SISTEMA DE MONITOREO INICIADO");

        while (activo) {
            try {
                // Actualizar reporte cada 3 segundos
                Thread.sleep(3000);
                imprimirTablero();
            } catch (InterruptedException e) {
                System.out.println("📊 Monitoreo detenido.");
                activo = false;
            }
        }
    }

    private void imprimirTablero() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("   🏥 REPORTE DE ESTADO - " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        System.out.println("=".repeat(50));

        // 1. Estado de la Cola
        System.out.println("📨 EMERGENCIAS EN ESPERA: " + cola.size());
        if (cola.size() > 5) {
            System.out.println("   ⚠️ ALERTA: Alta demanda de servicios!");
        }

        // 2. Estado de Recursos (Llamamos al método que hicimos en el Pool)
        pool.imprimirEstado();

        System.out.println("=".repeat(50) + "\n");
    }
}
