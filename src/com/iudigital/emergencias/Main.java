package com.iudigital.emergencias;

import com.iudigital.emergencias.core.CallCenterGenerator;
import com.iudigital.emergencias.core.ColaEmergencias;
import com.iudigital.emergencias.core.Dispatcher;
import com.iudigital.emergencias.resources.AmbulancePool;
import com.iudigital.emergencias.util.SistemaLog;

public class Main {
    public static void main(String[] args) {
        System.out.println("🚑 SISTEMA DE GESTIÓN DE EMERGENCIAS - GRUPO 4 🚑");
        System.out.println("---------------------------------------------------");

        // 1. Inicializar la infraestructura (Singleton y Cola)
        AmbulancePool poolAmbulancias = AmbulancePool.getInstancia(); // Recurso compartido
        ColaEmergencias colaEmergencias = new ColaEmergencias();      // Cola compartida

        // 2. Crear los componentes (Hilos)
        // El CallCenter pone emergencias en la cola
        CallCenterGenerator callCenter = new CallCenterGenerator(colaEmergencias);

        // El Dispatcher saca de la cola y pide al pool
        Dispatcher dispatcher = new Dispatcher(colaEmergencias, poolAmbulancias);

        // El Monitor observa ambos
        SistemaLog monitor = new SistemaLog(colaEmergencias, poolAmbulancias);

        // 3. Iniciar los Hilos
        Thread hiloCallCenter = new Thread(callCenter);
        Thread hiloDispatcher = new Thread(dispatcher);
        Thread hiloMonitor = new Thread(monitor);

        hiloCallCenter.start();
        hiloDispatcher.start();
        hiloMonitor.start();

        // Iniciar interfaz gráfica (Corre en su propio hilo de Swing)
        javax.swing.SwingUtilities.invokeLater(() -> {
            new com.iudigital.emergencias.util.TableroGrafico(colaEmergencias, poolAmbulancias);
        });

        // 4. Mantener el sistema corriendo un tiempo y luego apagar (Opcional)
        try {
            // Dejar correr la simulación por 60 segundos
            Thread.sleep(60000);

            System.out.println("\n🛑 TIEMPO DE SIMULACIÓN FINALIZADO. DETENIENDO SISTEMA...");
            callCenter.detener();
            // (Podríamos implementar métodos detener() en los otros hilos también)
            System.exit(0);

        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
