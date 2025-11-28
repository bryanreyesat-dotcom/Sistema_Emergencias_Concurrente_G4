package com.iudigital.emergencias.core;

import com.iudigital.emergencias.model.Emergencia;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.Comparator;

public class ColaEmergencias {
    private final BlockingQueue<Emergencia> cola;

    public ColaEmergencias() {
        // Capacidad inicial de 11 (estándar), ordenada por prioridad (Mayor a Menor)
        this.cola = new PriorityBlockingQueue<>(11,
                Comparator.comparingInt(Emergencia::calcularPrioridad).reversed()
        );
    }

    public void put(Emergencia emergencia) throws InterruptedException {
        cola.put(emergencia);
        // Este print es útil, pero luego lo mejoraremos con el Logger de tu parte
        System.out.println("📥 NUEVA EMERGENCIA: " + emergencia.getId() + " [Prioridad: " + emergencia.calcularPrioridad() + "]");
    }

    public Emergencia take() throws InterruptedException {
        // .take() bloquea el hilo si la cola está vacía (ideal para el Dispatcher)
        Emergencia emergencia = cola.take();
        return emergencia;
    }

    public int size() {
        return cola.size();
    }

    public boolean isEmpty() {
        return cola.isEmpty();
    }
}