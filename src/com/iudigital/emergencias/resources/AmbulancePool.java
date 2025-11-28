package com.iudigital.emergencias.resources;

import com.iudigital.emergencias.model.Ubicacion;
import java.util.ArrayList;
import java.util.List;

public class AmbulancePool {
    // Patrón Singleton: Solo existe una instancia de la central de ambulancias
    private static AmbulancePool instancia;

    private List<Ambulancia> ambulancias;

    // Constructor privado para evitar que otros creen instancias con 'new'
    private AmbulancePool() {
        ambulancias = new ArrayList<>();
        inicializarFlota();
    }

    // Método estático para obtener la única instancia (Thread-Safe básico)
    public static synchronized AmbulancePool getInstancia() {
        if (instancia == null) {
            instancia = new AmbulancePool();
        }
        return instancia;
    }

    private void inicializarFlota() {
        // Creamos 5 ambulancias en la base central (0,0)
        for (int i = 1; i <= 5; i++) {
            ambulancias.add(new Ambulancia(i, new Ubicacion(0, 0)));
        }
    }

    /**
     * Intenta obtener una ambulancia disponible.
     * Este método es SYNCHRONIZED para evitar Race Conditions (dos hilos tomando la misma).
     */
    public synchronized Ambulancia solicitarAmbulancia() {
        for (Ambulancia amb : ambulancias) {
            if (amb.isDisponible()) {
                return amb; // Retorna la primera que encuentre libre
            }
        }
        return null; // No hay recursos disponibles
    }

    public synchronized void liberarAmbulancia(Ambulancia ambulancia) {
        // En este diseño simple, la ambulancia cambia su flag interno,
        // pero aquí podríamos notificar a hilos en espera (wait/notify).
        System.out.println("📢 Central: Ambulancia " + ambulancia.getId() + " reportada como disponible.");
    }

    // Método auxiliar para ver el estado en consola (para el Monitor)
    public synchronized void imprimirEstado() {
        long libres = ambulancias.stream().filter(Ambulancia::isDisponible).count();
        System.out.println("--- ESTADO RECURSOS: " + libres + "/" + ambulancias.size() + " disponibles ---");
    }
    // Agrega esto al final de AmbulancePool.java antes de cerrar la llave }
    public List<Ambulancia> getListaAmbulancias() {
        return ambulancias;
    }
}
