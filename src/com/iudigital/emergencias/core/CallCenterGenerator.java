package com.iudigital.emergencias.core;

import com.iudigital.emergencias.model.Emergencia;
import com.iudigital.emergencias.model.TipoGravedad;
import com.iudigital.emergencias.model.Ubicacion;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public class CallCenterGenerator extends Thread {
    private final ColaEmergencias cola;
    private final Random random;
    private final AtomicInteger contadorEmergencias;
    private volatile boolean running;

    private static final int MIN_TIEMPO_ENTRE_LLAMADAS = 1000;
    private static final int MAX_TIEMPO_ENTRE_LLAMADAS = 5000;
    private static final int AREA_SIMULACION = 100;

    public CallCenterGenerator(ColaEmergencias cola) {
        this.cola = cola;
        this.random = new Random();
        this.contadorEmergencias = new AtomicInteger(1);
        this.running = true;
        this.setName("CallCenter-Generator");
    }

    @Override
    public void run() {
        System.out.println("🚨 INICIANDO GENERADOR DE EMERGENCIAS");

        while (running && !Thread.currentThread().isInterrupted()) {
            try {
                Emergencia emergencia = generarEmergenciaAleatoria();

                cola.put(emergencia);

                // Simular tiempo de espera entre llamadas
                int tiempoEntreLlamadas = MIN_TIEMPO_ENTRE_LLAMADAS +
                        random.nextInt(MAX_TIEMPO_ENTRE_LLAMADAS - MIN_TIEMPO_ENTRE_LLAMADAS);

                Thread.sleep(tiempoEntreLlamadas);

            } catch (InterruptedException e) {
                System.out.println("⏹️ Generador de emergencias interrumpido");
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                System.err.println("Error generando emergencia: " + e.getMessage());
                e.printStackTrace();
            }
        }

        System.out.println("GENERADOR DE EMERGENCIAS DETENIDO. Total generadas: " + (contadorEmergencias.get() - 1));
    }

    private Emergencia generarEmergenciaAleatoria() {
        // Genera ID tipo "E-0001"
        String id = "E-" + String.format("%04d", contadorEmergencias.getAndIncrement());

        TipoGravedad gravedad = generarGravedadAleatoria();
        Ubicacion ubicacion = generarUbicacionAleatoria();

        return new Emergencia(id, gravedad, ubicacion);
    }

    private TipoGravedad generarGravedadAleatoria() {
        int probabilidad = random.nextInt(100);

        if (probabilidad < 20) {
            return TipoGravedad.ALTA; // 20% probabilidad
        } else if (probabilidad < 50) {
            return TipoGravedad.MEDIA; // 30% probabilidad
        } else {
            return TipoGravedad.BAJA; // 50% probabilidad
        }
    }

    private Ubicacion generarUbicacionAleatoria() {
        int x = random.nextInt(AREA_SIMULACION);
        int y = random.nextInt(AREA_SIMULACION);
        return new Ubicacion(x, y);
    }

    public void detener() {
        this.running = false;
        this.interrupt();
    }

    public int getTotalEmergenciasGeneradas() {
        return contadorEmergencias.get() - 1;
    }
}
