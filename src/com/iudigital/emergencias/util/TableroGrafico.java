package com.iudigital.emergencias.util;

import com.iudigital.emergencias.core.ColaEmergencias;
import com.iudigital.emergencias.resources.AmbulancePool;
import com.iudigital.emergencias.resources.Ambulancia;

import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.border.EmptyBorder;

public class TableroGrafico extends JFrame {
    private final ColaEmergencias cola;
    private final AmbulancePool pool;

    private JLabel lblReloj;
    private JLabel lblCola;
    private JProgressBar barraCola;
    private JPanel panelAmbulancias;

    public TableroGrafico(ColaEmergencias cola, AmbulancePool pool) {
        this.cola = cola;
        this.pool = pool;
        configurarVentana();
        iniciarTimerActualizacion();
    }

    private void configurarVentana() {
        setTitle("🚑 Centro de Control de Emergencias - Grupo 4");
        setSize(700, 500); // Un poco más ancho para las barras
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(30, 30, 30));

        // --- TOP ---
        JPanel panelTop = new JPanel(new GridLayout(3, 1));
        panelTop.setBackground(new Color(30, 30, 30));
        panelTop.setBorder(new EmptyBorder(10, 20, 10, 20));

        lblReloj = new JLabel("00:00:00");
        lblReloj.setForeground(Color.CYAN);
        lblReloj.setFont(new Font("Monospaced", Font.BOLD, 30));
        lblReloj.setHorizontalAlignment(SwingConstants.CENTER);

        lblCola = new JLabel("ESPERANDO LLAMADAS...");
        lblCola.setForeground(Color.WHITE);
        lblCola.setFont(new Font("Arial", Font.BOLD, 16));
        lblCola.setHorizontalAlignment(SwingConstants.CENTER);

        barraCola = new JProgressBar(0, 20);
        barraCola.setForeground(new Color(220, 53, 69));
        barraCola.setStringPainted(true);

        panelTop.add(lblReloj);
        panelTop.add(lblCola);
        panelTop.add(barraCola);
        add(panelTop, BorderLayout.NORTH);

        // --- CENTER (AMBULANCIAS) ---
        panelAmbulancias = new JPanel(new GridLayout(5, 1, 15, 15)); // Espacio entre barras
        panelAmbulancias.setBackground(new Color(40, 40, 40));
        panelAmbulancias.setBorder(new EmptyBorder(20, 30, 20, 30));
        add(panelAmbulancias, BorderLayout.CENTER);

        setVisible(true);
    }

    private void iniciarTimerActualizacion() {
        // Actualizar rápido (cada 100ms) para que la animación sea fluida
        Timer timer = new Timer(100, e -> actualizarInterfaz());
        timer.start();
    }

    private void actualizarInterfaz() {
        // Reloj
        lblReloj.setText(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));

        // Cola
        int nCola = cola.size();
        lblCola.setText("EMERGENCIAS EN ESPERA: " + nCola);
        barraCola.setValue(nCola);
        barraCola.setForeground(nCola > 5 ? Color.RED : Color.GREEN);

        // Ambulancias
        panelAmbulancias.removeAll();
        List<Ambulancia> lista = pool.getListaAmbulancias();

        for (Ambulancia a : lista) {
            JPanel panelFila = new JPanel(new BorderLayout(10, 0));
            panelFila.setBackground(new Color(40, 40, 40));

            // Icono y Texto
            JLabel lblNombre = new JLabel("🚑 AMB-" + a.getId());
            lblNombre.setForeground(Color.WHITE);
            lblNombre.setFont(new Font("Arial", Font.BOLD, 14));
            lblNombre.setPreferredSize(new Dimension(80, 20));

            // Barra de Progreso Individual
            JProgressBar barraAmb = new JProgressBar(0, 100);
            barraAmb.setValue(a.getPorcentajeProgreso());
            barraAmb.setStringPainted(true);

            if (a.isDisponible()) {
                barraAmb.setString("DISPONIBLE");
                barraAmb.setForeground(new Color(40, 167, 69)); // Verde
                barraAmb.setValue(100);
            } else {
                barraAmb.setString(a.getAccionActual() + " [" + a.getPorcentajeProgreso() + "%]");
                barraAmb.setForeground(new Color(255, 193, 7)); // Amarillo
            }

            panelFila.add(lblNombre, BorderLayout.WEST);
            panelFila.add(barraAmb, BorderLayout.CENTER);

            panelAmbulancias.add(panelFila);
        }

        panelAmbulancias.revalidate();
        panelAmbulancias.repaint();
    }
}