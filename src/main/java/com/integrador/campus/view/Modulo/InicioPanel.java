package com.integrador.campus.view.Modulo;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Map;

/**
 * Vista dedicada del módulo de Inicio (Dashboard).
 * Contiene únicamente componentes Swing y métodos set/mostrar para renderizar
 * tarjetas independientes según el rol del usuario autenticado.
 */
public class InicioPanel extends JPanel {

    private final Color azulOscuro = new Color(25, 45, 80);
    private final Color azulMedio = new Color(44, 78, 125);
    private final Color fondo = new Color(245, 247, 251);
    private final Color texto = new Color(45, 55, 72);

    private final JPanel panelTarjetas;
    private final JPanel panelBienvenida;

    /**
     * Constructor que inicializa la estructura del panel de inicio.
     */
    public InicioPanel() {
        setLayout(new BorderLayout(0, 20));
        setBackground(fondo);

        panelTarjetas = new JPanel();
        panelTarjetas.setOpaque(false);

        panelBienvenida = construirPanelBienvenida();

        add(panelTarjetas, BorderLayout.CENTER);
        add(panelBienvenida, BorderLayout.SOUTH);
    }

    /**
     * Renderiza las tarjetas independientes exclusivas del rol ADMIN:
     * una tarjeta por cada rol del sistema, una para Estudiantes Matriculados y una para Total Usuarios.
     */
    public void mostrarTarjetasAdmin(Map<String, Integer> usuariosPorRol, int totalUsuarios, int totalMatriculados) {
        panelTarjetas.removeAll();
        panelTarjetas.setVisible(true);
        panelTarjetas.setLayout(new GridLayout(0, 3, 16, 16));

        Color[] paleta = {
                new Color(25, 45, 80),
                new Color(44, 78, 125),
                new Color(30, 110, 70),
                new Color(140, 80, 20),
                new Color(100, 60, 130)
        };
        int idx = 0;
        for (Map.Entry<String, Integer> entry : usuariosPorRol.entrySet()) {
            Color acento = paleta[idx % paleta.length];
            panelTarjetas.add(crearTarjeta(
                    formatearTituloRol(entry.getKey()),
                    String.valueOf(entry.getValue()),
                    "Usuarios registrados con rol " + entry.getKey(),
                    acento
            ));
            idx++;
        }

        panelTarjetas.add(crearTarjeta(
                "Estudiantes Matriculados",
                String.valueOf(totalMatriculados),
                "Matrículas activas en el sistema",
                new Color(18, 97, 160)
        ));

        panelTarjetas.add(crearTarjeta(
                "Total de Usuarios",
                String.valueOf(totalUsuarios),
                "Cuentas registradas en Campus SIE",
                azulOscuro
        ));

        remove(panelBienvenida);
        add(panelTarjetas, BorderLayout.CENTER);
        add(panelBienvenida, BorderLayout.SOUTH);
        revalidate();
        repaint();
    }

    /**
     * Renderiza únicamente las tarjetas correspondientes a la gestión de REGISTRO ACADEMICO:
     * Docentes Registrados, Estudiantes Registrados y Estudiantes Matriculados.
     */
    public void mostrarTarjetasRegistroAcademico(int docentes, int estudiantes, int totalMatriculados) {
        panelTarjetas.removeAll();
        panelTarjetas.setVisible(true);
        panelTarjetas.setLayout(new GridLayout(1, 3, 18, 18));

        panelTarjetas.add(crearTarjeta(
                "Docentes Registrados",
                String.valueOf(docentes),
                "Personal docente activo en el sistema",
                new Color(30, 110, 70)
        ));
        panelTarjetas.add(crearTarjeta(
                "Estudiantes Registrados",
                String.valueOf(estudiantes),
                "Cuentas de estudiantes creadas",
                azulMedio
        ));
        panelTarjetas.add(crearTarjeta(
                "Estudiantes Matriculados",
                String.valueOf(totalMatriculados),
                "Matrículas activas en cursos",
                new Color(18, 97, 160)
        ));

        remove(panelBienvenida);
        add(panelTarjetas, BorderLayout.CENTER);
        add(panelBienvenida, BorderLayout.SOUTH);
        revalidate();
        repaint();
    }

    /**
     * Oculta las tarjetas estadísticas y muestra únicamente el panel de bienvenida
     * para roles como DOCENTE, ESTUDIANTE o PADRE.
     */
    public void mostrarSoloBienvenida() {
        panelTarjetas.removeAll();
        panelTarjetas.setVisible(false);
        remove(panelBienvenida);
        add(panelBienvenida, BorderLayout.NORTH);
        revalidate();
        repaint();
    }

    private JPanel construirPanelBienvenida() {
        JPanel bienvenida = new JPanel();
        bienvenida.setLayout(new BoxLayout(bienvenida, BoxLayout.Y_AXIS));
        bienvenida.setBackground(Color.WHITE);
        bienvenida.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(228, 233, 241)),
                new EmptyBorder(22, 25, 22, 25)
        ));

        JLabel tituloBienvenida = new JLabel("Bienvenido a Campus SIE");
        tituloBienvenida.setFont(new Font("SansSerif", Font.BOLD, 20));
        tituloBienvenida.setForeground(azulOscuro);

        JLabel descripcion = new JLabel(
                "<html>Administra la información escolar desde un solo lugar.<br>Selecciona un módulo en el menú lateral para comenzar.</html>"
        );
        descripcion.setFont(new Font("SansSerif", Font.PLAIN, 14));
        descripcion.setForeground(texto);

        bienvenida.add(tituloBienvenida);
        bienvenida.add(Box.createVerticalStrut(12));
        bienvenida.add(descripcion);
        return bienvenida;
    }

    private JPanel crearTarjeta(String titulo, String valor, String descripcion, Color colorAcento) {
        JPanel tarjeta = new JPanel();
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 1, 1, 1, colorAcento),
                new EmptyBorder(18, 20, 18, 20)
        ));

        JLabel lblNombre = new JLabel(titulo);
        lblNombre.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblNombre.setForeground(texto);

        JLabel lblValor = new JLabel(valor);
        lblValor.setFont(new Font("SansSerif", Font.BOLD, 30));
        lblValor.setForeground(colorAcento);

        JLabel lblDescripcion = new JLabel("<html>" + descripcion + "</html>");
        lblDescripcion.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblDescripcion.setForeground(new Color(115, 125, 140));

        tarjeta.add(lblNombre);
        tarjeta.add(Box.createVerticalStrut(12));
        tarjeta.add(lblValor);
        tarjeta.add(Box.createVerticalStrut(8));
        tarjeta.add(lblDescripcion);

        return tarjeta;
    }

    private String formatearTituloRol(String rol) {
        if (rol == null) return "Usuarios";
        switch (rol.trim().toUpperCase()) {
            case "ADMIN": return "Administradores";
            case "DOCENTE": return "Docentes";
            case "PADRE": return "Padres / Acudientes";
            case "ESTUDIANTE": return "Estudiantes";
            case "REGISTRO ACADEMICO":
            case "REGISTRO_ACADEMICO": return "Registro Académico";
            default: return rol;
        }
    }
}
