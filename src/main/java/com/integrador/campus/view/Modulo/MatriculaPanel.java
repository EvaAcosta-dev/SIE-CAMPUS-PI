package com.integrador.campus.view.Modulo;

import com.formdev.flatlaf.FlatClientProperties;
import com.integrador.campus.model.Cursos;
import com.integrador.campus.model.Estudiante;
import com.integrador.campus.model.Matricula;
import com.integrador.campus.service.MatriculaService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;

/**
 * Vista del módulo de Matrículas.
 * Sigue la plantilla visual estándar de dos columnas (Formulario izquierdo + Tabla derecha)
 * y se comunica exclusivamente con MatriculaService.
 */
public class MatriculaPanel extends JPanel {

    private final Color azulOscuro = new Color(25, 45, 80);
    private final Color fondo = new Color(245, 247, 251);

    private final MatriculaService matriculaService = new MatriculaService();

    // Componentes del formulario
    private final JComboBox<Estudiante> cmbEstudiante;
    private final JComboBox<Cursos> cmbCurso;
    private final JComboBox<String> cmbEstado;
    private final JTextField txtObservacion;

    // Botones de acción
    private final JButton btnGuardar;
    private final JButton btnActualizar;
    private final JButton btnEliminar;
    private final JButton btnLimpiar;

    // Componentes de búsqueda y tabla
    private final JTextField txtBuscar;
    private final JButton btnBuscar;
    private final JButton btnMostrarTodos;
    private final JTable tabla;
    private final DefaultTableModel modeloTabla;

    private int idMatriculaSeleccionada = -1;

    /**
     * Constructor que inicializa el layout estándar de dos columnas, los selectores dinámicos
     * y los eventos de interacción con MatriculaService.
     */
    public MatriculaPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(fondo);
        setBorder(new EmptyBorder(15, 15, 15, 15));

        // ==================== PANEL IZQUIERDO: FORMULARIO ====================
        JPanel panelFormulario = new JPanel();
        panelFormulario.setLayout(new BoxLayout(panelFormulario, BoxLayout.Y_AXIS));
        panelFormulario.setBackground(Color.WHITE);
        panelFormulario.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel lblTitulo = new JLabel("Gestión de Matrículas");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setForeground(azulOscuro);
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDescripcion = new JLabel("Vincula un estudiante a un curso académico.");
        lblDescripcion.setForeground(new Color(110, 120, 135));
        lblDescripcion.setAlignmentX(Component.LEFT_ALIGNMENT);

        cmbEstudiante = crearCombo();
        cmbCurso = crearCombo();
        cmbEstado = new JComboBox<>(new String[]{"ACTIVO", "RETIRADO", "TRASLADO"});
        configurarCampo(cmbEstado);

        txtObservacion = crearCampo("Observación de matrícula (opcional)");

        btnGuardar = crearBoton("Guardar matrícula");
        btnActualizar = crearBoton("Actualizar");
        btnEliminar = crearBoton("Eliminar");
        btnLimpiar = crearBoton("Limpiar");

        panelFormulario.add(lblTitulo);
        panelFormulario.add(Box.createVerticalStrut(5));
        panelFormulario.add(lblDescripcion);
        panelFormulario.add(Box.createVerticalStrut(18));

        agregarCampo(panelFormulario, "Estudiante", cmbEstudiante);
        agregarCampo(panelFormulario, "Curso académico", cmbCurso);
        agregarCampo(panelFormulario, "Estado", cmbEstado);
        agregarCampo(panelFormulario, "Observación", txtObservacion);

        btnGuardar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnGuardar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        panelFormulario.add(btnGuardar);
        panelFormulario.add(Box.createVerticalStrut(8));

        JPanel panelSecundarios = new JPanel(new GridLayout(0, 2, 8, 8));
        panelSecundarios.setOpaque(false);
        panelSecundarios.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelSecundarios.add(btnActualizar);
        panelSecundarios.add(btnEliminar);
        panelSecundarios.add(btnLimpiar);
        panelFormulario.add(panelSecundarios);

        JScrollPane scrollFormulario = new JScrollPane(panelFormulario,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollFormulario.setBorder(null);
        scrollFormulario.getVerticalScrollBar().setUnitIncrement(16);
        scrollFormulario.setPreferredSize(new Dimension(340, 0));

        // ==================== PANEL DERECHO: BÚSQUEDA Y TABLA ====================
        JPanel panelTabla = new JPanel(new BorderLayout(0, 15));
        panelTabla.setBackground(fondo);

        JLabel lblLista = new JLabel("Matrículas registradas");
        lblLista.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblLista.setForeground(azulOscuro);

        JPanel panelBusqueda = new JPanel(new BorderLayout(8, 0));
        panelBusqueda.setBackground(Color.WHITE);
        panelBusqueda.setBorder(new EmptyBorder(12, 12, 12, 12));

        txtBuscar = new JTextField();
        txtBuscar.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT,
                "Buscar por estudiante, curso o estado...");
        txtBuscar.putClientProperty(FlatClientProperties.STYLE, "showClearButton: true");

        btnBuscar = new JButton("Buscar");
        btnMostrarTodos = new JButton("Mostrar todos");

        JPanel accionesBusqueda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        accionesBusqueda.setOpaque(false);
        accionesBusqueda.add(btnBuscar);
        accionesBusqueda.add(btnMostrarTodos);

        panelBusqueda.add(txtBuscar, BorderLayout.CENTER);
        panelBusqueda.add(accionesBusqueda, BorderLayout.EAST);

        String[] columnas = {"ID", "Estudiante", "Curso", "Estado", "Observación", "Fecha"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabla = new JTable(modeloTabla);
        tabla.setRowHeight(34);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoCreateRowSorter(true);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setFillsViewportHeight(true);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(225, 230, 238)));

        JPanel centroTabla = new JPanel(new BorderLayout(0, 12));
        centroTabla.setOpaque(false);
        centroTabla.add(panelBusqueda, BorderLayout.NORTH);
        centroTabla.add(scroll, BorderLayout.CENTER);

        panelTabla.add(lblLista, BorderLayout.NORTH);
        panelTabla.add(centroTabla, BorderLayout.CENTER);

        add(scrollFormulario, BorderLayout.WEST);
        add(panelTabla, BorderLayout.CENTER);

        btnActualizar.setEnabled(false);
        btnEliminar.setEnabled(false);

        configurarEventos();
        cargarCombos();
        cargarTabla("");
    }

    /**
     * Registra los escuchadores de botones, tabla y búsqueda en tiempo real.
     */
    private void configurarEventos() {
        btnGuardar.addActionListener(e -> guardar());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e -> eliminar());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnBuscar.addActionListener(e -> cargarTabla(txtBuscar.getText().trim()));
        btnMostrarTodos.addActionListener(e -> {
            txtBuscar.setText("");
            cargarCombos();
            cargarTabla("");
        });

        txtBuscar.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                cargarTabla(txtBuscar.getText().trim());
            }
        });

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabla.getSelectedRow() >= 0) {
                seleccionarFila();
            }
        });
    }

    /**
     * Carga dinámicamente los selectores de Estudiantes y Cursos desde la base de datos vía Service.
     */
    private void cargarCombos() {
        try {
            cmbEstudiante.removeAllItems();
            for (Estudiante est : matriculaService.listarEstudiantes()) {
                cmbEstudiante.addItem(est);
            }

            cmbCurso.removeAllItems();
            for (Cursos curso : matriculaService.listarCursos()) {
                cmbCurso.addItem(curso);
            }
        } catch (Exception ex) {
            mostrarError("Error al cargar selectores: " + ex.getMessage());
        }
    }

    /**
     * Consulta y muestra las matrículas en la tabla aplicando el filtro indicado.
     */
    private void cargarTabla(String filtro) {
        try {
            List<Matricula> lista = matriculaService.listarMatriculas(filtro);
            modeloTabla.setRowCount(0);
            for (Matricula m : lista) {
                modeloTabla.addRow(new Object[]{
                        m.getIdMatricula(),
                        m.getNombreEstudiante() != null ? m.getNombreEstudiante() : "ID " + m.getIdEstudiante(),
                        m.getNombreCurso() != null ? m.getNombreCurso() : "ID " + m.getIdCurso(),
                        m.getEstado(),
                        m.getObservacion() != null ? m.getObservacion() : "",
                        m.getFechaMatricula() != null ? m.getFechaMatricula().toString() : ""
                });
            }
        } catch (Exception ex) {
            mostrarError("Error al listar matrículas: " + ex.getMessage());
        }
    }

    /**
     * Valida y registra una nueva matrícula mediante MatriculaService.
     */
    private void guardar() {
        try {
            Estudiante est = (Estudiante) cmbEstudiante.getSelectedItem();
            Cursos curso = (Cursos) cmbCurso.getSelectedItem();

            Matricula m = new Matricula();
            m.setIdEstudiante(est != null ? est.getIdEstudiante() : 0);
            m.setIdCurso(curso != null ? curso.getIdCurso() : 0);
            m.setEstado(String.valueOf(cmbEstado.getSelectedItem()));
            m.setObservacion(txtObservacion.getText().trim());

            matriculaService.registrarMatricula(m);
            mostrarMensaje("Matrícula registrada correctamente.");
            limpiarFormulario();
            cargarTabla(txtBuscar.getText().trim());
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    /**
     * Actualiza la matrícula seleccionada en la tabla mediante MatriculaService.
     */
    private void actualizar() {
        if (idMatriculaSeleccionada <= 0) {
            mostrarError("Seleccione una matrícula de la tabla.");
            return;
        }
        try {
            Estudiante est = (Estudiante) cmbEstudiante.getSelectedItem();
            Cursos curso = (Cursos) cmbCurso.getSelectedItem();

            Matricula m = new Matricula();
            m.setIdMatricula(idMatriculaSeleccionada);
            m.setIdEstudiante(est != null ? est.getIdEstudiante() : 0);
            m.setIdCurso(curso != null ? curso.getIdCurso() : 0);
            m.setEstado(String.valueOf(cmbEstado.getSelectedItem()));
            m.setObservacion(txtObservacion.getText().trim());

            matriculaService.actualizarMatricula(m);
            mostrarMensaje("Matrícula actualizada correctamente.");
            limpiarFormulario();
            cargarTabla(txtBuscar.getText().trim());
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    /**
     * Elimina la matrícula seleccionada previa confirmación del usuario.
     */
    private void eliminar() {
        if (idMatriculaSeleccionada <= 0) {
            mostrarError("Seleccione una matrícula de la tabla.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "¿Desea eliminar la matrícula seleccionada?",
                "Confirmar operación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            matriculaService.eliminarMatricula(idMatriculaSeleccionada);
            mostrarMensaje("Matrícula eliminada correctamente.");
            limpiarFormulario();
            cargarTabla(txtBuscar.getText().trim());
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    /**
     * Carga en el formulario los datos de la fila seleccionada en la tabla.
     */
    private void seleccionarFila() {
        int viewRow = tabla.getSelectedRow();
        if (viewRow < 0) return;
        int row = tabla.convertRowIndexToModel(viewRow);

        idMatriculaSeleccionada = Integer.parseInt(modeloTabla.getValueAt(row, 0).toString());
        String nombreEst = modeloTabla.getValueAt(row, 1).toString();
        String nombreCurso = modeloTabla.getValueAt(row, 2).toString();
        String estado = modeloTabla.getValueAt(row, 3).toString();
        String obs = modeloTabla.getValueAt(row, 4).toString();

        seleccionarEstudiantePorNombre(nombreEst);
        seleccionarCursoPorNombre(nombreCurso);
        cmbEstado.setSelectedItem(estado);
        txtObservacion.setText(obs);

        btnGuardar.setEnabled(false);
        btnActualizar.setEnabled(true);
        btnEliminar.setEnabled(true);
    }

    private void seleccionarEstudiantePorNombre(String nombreCompleto) {
        for (int i = 0; i < cmbEstudiante.getItemCount(); i++) {
            Estudiante e = cmbEstudiante.getItemAt(i);
            if ((e.getNombre() + " " + e.getApellido()).equalsIgnoreCase(nombreCompleto)) {
                cmbEstudiante.setSelectedIndex(i);
                return;
            }
        }
    }

    private void seleccionarCursoPorNombre(String nombreCurso) {
        for (int i = 0; i < cmbCurso.getItemCount(); i++) {
            Cursos c = cmbCurso.getItemAt(i);
            if (c.getNombreCurso() != null && c.getNombreCurso().equalsIgnoreCase(nombreCurso)) {
                cmbCurso.setSelectedIndex(i);
                return;
            }
        }
    }

    /**
     * Restablece los controles del formulario al estado inicial.
     */
    private void limpiarFormulario() {
        idMatriculaSeleccionada = -1;
        if (cmbEstudiante.getItemCount() > 0) cmbEstudiante.setSelectedIndex(0);
        if (cmbCurso.getItemCount() > 0) cmbCurso.setSelectedIndex(0);
        cmbEstado.setSelectedIndex(0);
        txtObservacion.setText("");
        tabla.clearSelection();

        btnGuardar.setEnabled(true);
        btnActualizar.setEnabled(false);
        btnEliminar.setEnabled(false);
    }

    // ==================== MÉTODOS AUXILIARES DE ESTILO ====================

    private <T> JComboBox<T> crearCombo() {
        JComboBox<T> combo = new JComboBox<>();
        configurarCampo(combo);
        return combo;
    }

    private JTextField crearCampo(String placeholder) {
        JTextField campo = new JTextField();
        campo.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        configurarCampo(campo);
        return campo;
    }

    private void configurarCampo(JComponent campo) {
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
    }

    private JButton crearBoton(String texto) {
        JButton boton = new JButton(texto);
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setBackground(azulOscuro);
        boton.setForeground(Color.WHITE);
        boton.putClientProperty(FlatClientProperties.STYLE, "buttonType: bold");
        return boton;
    }

    private void agregarCampo(JPanel panel, String etiqueta, JComponent campo) {
        JLabel label = new JLabel(etiqueta);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
        panel.add(campo);
        panel.add(Box.createVerticalStrut(10));
    }

    private void mostrarMensaje(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
