package com.integrador.campus.view.Modulo;

import com.formdev.flatlaf.FlatClientProperties;
import com.integrador.campus.model.Usuario;
import com.integrador.campus.service.UsuarioService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Vista del Perfil de Usuario autenticado.
 * Muestra la información personal del usuario en modo solo lectura (campos deshabilitados)
 * y ofrece un formulario seguro para cambiar su contraseña mediante UsuarioService.
 */
public class PerfilPanel extends JPanel {

    private final Color azulOscuro = new Color(25, 45, 80);
    private final Color fondo = new Color(245, 247, 251);

    private final UsuarioService usuarioService = new UsuarioService();
    private final int idUsuarioAutenticado;

    // Campos de solo lectura
    private final JTextField txtNombre;
    private final JTextField txtApellido;
    private final JTextField txtCorreo;
    private final JTextField txtRol;
    private final JTextField txtEstado;

    // Campos de cambio de contraseña
    private final JPasswordField txtPassActual;
    private final JPasswordField txtPassNueva;
    private final JPasswordField txtPassConfirmar;
    private final JButton btnCambiarContrasena;

    /**
     * Constructor que inicializa las tarjetas de perfil (solo lectura) y seguridad (cambio de contraseña).
     */
    public PerfilPanel(int idUsuarioAutenticado) {
        this.idUsuarioAutenticado = idUsuarioAutenticado;

        setLayout(new GridLayout(1, 2, 20, 0));
        setBackground(fondo);
        setBorder(new EmptyBorder(15, 15, 15, 15));

        // ==================== TARJETA IZQUIERDA: DATOS DE SOLO LECTURA ====================
        JPanel cardDatos = new JPanel();
        cardDatos.setLayout(new BoxLayout(cardDatos, BoxLayout.Y_AXIS));
        cardDatos.setBackground(Color.WHITE);
        cardDatos.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 238)),
                new EmptyBorder(25, 25, 25, 25)
        ));

        JLabel lblTituloPerfil = new JLabel("Mi Perfil de Usuario");
        lblTituloPerfil.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTituloPerfil.setForeground(azulOscuro);
        lblTituloPerfil.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSubPerfil = new JLabel("Información de tu cuenta en modo solo lectura.");
        lblSubPerfil.setForeground(new Color(110, 120, 135));
        lblSubPerfil.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtNombre = crearCampoSoloLectura();
        txtApellido = crearCampoSoloLectura();
        txtCorreo = crearCampoSoloLectura();
        txtRol = crearCampoSoloLectura();
        txtEstado = crearCampoSoloLectura();

        cardDatos.add(lblTituloPerfil);
        cardDatos.add(Box.createVerticalStrut(5));
        cardDatos.add(lblSubPerfil);
        cardDatos.add(Box.createVerticalStrut(20));

        agregarCampo(cardDatos, "Nombre", txtNombre);
        agregarCampo(cardDatos, "Apellido", txtApellido);
        agregarCampo(cardDatos, "Correo electrónico", txtCorreo);
        agregarCampo(cardDatos, "Rol asignado", txtRol);
        agregarCampo(cardDatos, "Estado de la cuenta", txtEstado);
        cardDatos.add(Box.createVerticalGlue());

        // ==================== TARJETA DERECHA: CAMBIO DE CONTRASEÑA ====================
        JPanel cardSeguridad = new JPanel();
        cardSeguridad.setLayout(new BoxLayout(cardSeguridad, BoxLayout.Y_AXIS));
        cardSeguridad.setBackground(Color.WHITE);
        cardSeguridad.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 238)),
                new EmptyBorder(25, 25, 25, 25)
        ));

        JLabel lblTituloSeguridad = new JLabel("Seguridad y Contraseña");
        lblTituloSeguridad.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTituloSeguridad.setForeground(azulOscuro);
        lblTituloSeguridad.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSubSeguridad = new JLabel("Actualiza tu contraseña ingresando la clave actual.");
        lblSubSeguridad.setForeground(new Color(110, 120, 135));
        lblSubSeguridad.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtPassActual = crearCampoPassword("Ingresa tu contraseña actual");
        txtPassNueva = crearCampoPassword("Ingresa la nueva contraseña");
        txtPassConfirmar = crearCampoPassword("Confirma la nueva contraseña");

        btnCambiarContrasena = new JButton("Actualizar contraseña");
        btnCambiarContrasena.setFocusPainted(false);
        btnCambiarContrasena.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnCambiarContrasena.setBackground(azulOscuro);
        btnCambiarContrasena.setForeground(Color.WHITE);
        btnCambiarContrasena.putClientProperty(FlatClientProperties.STYLE, "buttonType: bold");
        btnCambiarContrasena.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnCambiarContrasena.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        cardSeguridad.add(lblTituloSeguridad);
        cardSeguridad.add(Box.createVerticalStrut(5));
        cardSeguridad.add(lblSubSeguridad);
        cardSeguridad.add(Box.createVerticalStrut(20));

        agregarCampo(cardSeguridad, "Contraseña actual", txtPassActual);
        agregarCampo(cardSeguridad, "Nueva contraseña", txtPassNueva);
        agregarCampo(cardSeguridad, "Confirmar nueva contraseña", txtPassConfirmar);
        cardSeguridad.add(Box.createVerticalStrut(10));
        cardSeguridad.add(btnCambiarContrasena);
        cardSeguridad.add(Box.createVerticalGlue());

        add(cardDatos);
        add(cardSeguridad);

        btnCambiarContrasena.addActionListener(e -> cambiarContrasena());

        cargarDatosPerfil();
    }

    /**
     * Consulta los datos del usuario autenticado desde UsuarioService y los carga en los campos no editables.
     */
    public void cargarDatosPerfil() {
        if (idUsuarioAutenticado <= 0) return;
        try {
            Usuario u = usuarioService.obtenerPerfilUsuario(idUsuarioAutenticado);
            txtNombre.setText(u.getNombre());
            txtApellido.setText(u.getApellido());
            txtCorreo.setText(u.getCorreo());
            txtRol.setText(u.getRol() != null ? u.getRol().getNombreRol() : "");
            txtEstado.setText(u.isActivo() ? "ACTIVO" : "INACTIVO");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar el perfil: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Valida y ejecuta el cambio de contraseña delegando la lógica a UsuarioService.
     */
    private void cambiarContrasena() {
        try {
            String actual = new String(txtPassActual.getPassword());
            String nueva = new String(txtPassNueva.getPassword());
            String confirmar = new String(txtPassConfirmar.getPassword());

            usuarioService.cambiarContrasena(idUsuarioAutenticado, actual, nueva, confirmar);

            JOptionPane.showMessageDialog(this, "Contraseña actualizada correctamente.",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
            txtPassActual.setText("");
            txtPassNueva.setText("");
            txtPassConfirmar.setText("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Validación", JOptionPane.WARNING_MESSAGE);
        }
    }

    private JTextField crearCampoSoloLectura() {
        JTextField campo = new JTextField();
        campo.setEditable(false);
        campo.setEnabled(false);
        campo.setDisabledTextColor(new Color(45, 55, 72));
        campo.setBackground(new Color(245, 247, 251));
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        return campo;
    }

    private JPasswordField crearCampoPassword(String placeholder) {
        JPasswordField campo = new JPasswordField();
        campo.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        campo.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        return campo;
    }

    private void agregarCampo(JPanel panel, String etiqueta, JComponent campo) {
        JLabel label = new JLabel(etiqueta);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
        panel.add(campo);
        panel.add(Box.createVerticalStrut(12));
    }
}
