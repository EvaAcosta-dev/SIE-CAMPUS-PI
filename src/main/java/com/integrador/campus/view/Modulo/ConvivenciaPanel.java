package com.integrador.campus.view.Modulo;

import com.formdev.flatlaf.FlatClientProperties;
import com.integrador.campus.model.Convivencia;
import com.integrador.campus.model.Cursos;
import com.integrador.campus.model.Docente;
import com.integrador.campus.model.Estudiante;
import com.integrador.campus.service.ConvivenciaService;
import com.toedter.calendar.JDateChooser;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.Date;
import java.util.List;

/**
 * Vista del módulo de Convivencia Escolar.
 * Implementa diseño estándar de dos columnas, filtro en cascada (Curso -> Estudiantes)
 * y comunicación exclusiva con ConvivenciaService.
 */
public class ConvivenciaPanel extends JPanel {

    private final Color azulOscuro = new Color(25, 45, 80);
    private final Color fondo = new Color(245, 247, 251);

    private final ConvivenciaService convivenciaService = new ConvivenciaService();
    private final int idUsuarioAutenticado;
    private final String rolAutenticado;

    // Componentes del formulario
    private final JComboBox<Cursos> cmbCurso;
    private final JComboBox<Estudiante> cmbEstudiante;
    private final JComboBox<Docente> cmbDocente;
    private final JDateChooser dateReporte;
    private final JComboBox<String> cmbTipoFalta;
    private final JComboBox<String> cmbEstado;
    private final JTextField txtObservacion;
    private final JTextField txtMedida;

    // Botones
    private final JButton btnGuardar;
    private final JButton btnActualizar;
    private final JButton btnEliminar;
    private final JButton btnLimpiar;

    // Búsqueda y tabla
    private final JTextField txtBuscar;
    private final JButton btnBuscar;
    private final JButton btnMostrarTodos;
    private final JTable tabla;
    private final DefaultTableModel modeloTabla;

    private int idConvivenciaSeleccionada = -1;

    public ConvivenciaPanel() {
        this(0, "ADMIN");
    }

    /**
     * Constructor principal: configura la interfaz de dos columnas, selectores dinámicos
     * y eventos de cascada y CRUD filtrando cursos según el rol.
     */
    public ConvivenciaPanel(int idUsuarioAutenticado, String rolAutenticado) {
        this.idUsuarioAutenticado = idUsuarioAutenticado;
        this.rolAutenticado = rolAutenticado != null ? rolAutenticado.trim().toUpperCase() : "ADMIN";
        setLayout(new BorderLayout(15, 15));
        setBackground(fondo);
        setBorder(new EmptyBorder(15, 15, 15, 15));

        // ==================== PANEL IZQUIERDO: FORMULARIO ====================
        JPanel panelFormulario = new JPanel();
        panelFormulario.setLayout(new BoxLayout(panelFormulario, BoxLayout.Y_AXIS));
        panelFormulario.setBackground(Color.WHITE);
        panelFormulario.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel lblTitulo = new JLabel("Gestión de Convivencia");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setForeground(azulOscuro);
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDescripcion = new JLabel("Registra reportes disciplinarios y seguimiento.");
        lblDescripcion.setForeground(new Color(110, 120, 135));
        lblDescripcion.setAlignmentX(Component.LEFT_ALIGNMENT);

        cmbCurso = crearCombo();
        cmbEstudiante = crearCombo();
        cmbDocente = crearCombo();

        dateReporte = new JDateChooser(new java.util.Date());
        dateReporte.setDateFormatString("yyyy-MM-dd");
        configurarCampo(dateReporte);

        cmbTipoFalta = new JComboBox<>(new String[]{"LEVE", "GRAVE", "GRAVISIMA"});
        configurarCampo(cmbTipoFalta);

        cmbEstado = new JComboBox<>(new String[]{"PENDIENTE", "EN_SEGUIMIENTO", "RESUELTO", "ARCHIVADO"});
        configurarCampo(cmbEstado);

        txtObservacion = crearCampo("Descripción del incidente");
        txtMedida = crearCampo("Medida disciplinaria / compromiso");

        btnGuardar = crearBoton("Guardar reporte");
        btnActualizar = crearBoton("Actualizar");
        btnEliminar = crearBoton("Eliminar");
        btnLimpiar = crearBoton("Limpiar");

        panelFormulario.add(lblTitulo);
        panelFormulario.add(Box.createVerticalStrut(5));
        panelFormulario.add(lblDescripcion);
        panelFormulario.add(Box.createVerticalStrut(18));

        agregarCampo(panelFormulario, "Curso (filtra estudiantes)", cmbCurso);
        agregarCampo(panelFormulario, "Estudiante", cmbEstudiante);
        agregarCampo(panelFormulario, "Docente que reporta", cmbDocente);
        agregarCampo(panelFormulario, "Fecha del reporte", dateReporte);
        agregarCampo(panelFormulario, "Tipo de falta", cmbTipoFalta);
        agregarCampo(panelFormulario, "Observación", txtObservacion);
        agregarCampo(panelFormulario, "Medida disciplinaria", txtMedida);
        agregarCampo(panelFormulario, "Estado", cmbEstado);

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

        JLabel lblLista = new JLabel("Reportes de convivencia");
        lblLista.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblLista.setForeground(azulOscuro);

        JPanel panelBusqueda = new JPanel(new BorderLayout(8, 0));
        panelBusqueda.setBackground(Color.WHITE);
        panelBusqueda.setBorder(new EmptyBorder(12, 12, 12, 12));

        txtBuscar = new JTextField();
        txtBuscar.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT,
                "Buscar por estudiante, docente, falta o estado...");
        txtBuscar.putClientProperty(FlatClientProperties.STYLE, "showClearButton: true");

        btnBuscar = new JButton("Buscar");
        btnMostrarTodos = new JButton("Mostrar todos");

        JPanel accionesBusqueda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        accionesBusqueda.setOpaque(false);
        accionesBusqueda.add(btnBuscar);
        accionesBusqueda.add(btnMostrarTodos);

        panelBusqueda.add(txtBuscar, BorderLayout.CENTER);
        panelBusqueda.add(accionesBusqueda, BorderLayout.EAST);

        String[] columnas = {"ID", "Estudiante", "Docente", "Fecha", "Falta", "Observación", "Medida", "Estado"};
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

        if ("PADRE".equals(this.rolAutenticado) || "ESTUDIANTE".equals(this.rolAutenticado)) {
            cmbCurso.setVisible(false);
            cmbDocente.setVisible(false);
            dateReporte.setVisible(false);
            cmbTipoFalta.setVisible(false);
            txtObservacion.setVisible(false);
            txtMedida.setVisible(false);
            cmbEstado.setVisible(false);
            btnGuardar.setVisible(false);
            btnActualizar.setVisible(false);
            btnEliminar.setVisible(false);
            btnLimpiar.setVisible(false);
        }

        configurarEventos();
        cargarCombos();
        cargarTabla("");
    }

    private void configurarEventos() {
        // Cascada Curso -> Estudiantes
        cmbCurso.addActionListener(e -> cargarEstudiantesPorCurso());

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

    private void cargarCombos() {
        try {
            cmbCurso.removeAllItems();
            for (Cursos c : convivenciaService.listarCursosPorRol(rolAutenticado, idUsuarioAutenticado)) {
                cmbCurso.addItem(c);
            }

            cmbDocente.removeAllItems();
            for (Docente d : convivenciaService.listarDocentes()) {
                cmbDocente.addItem(d);
            }

            cargarEstudiantesPorCurso();
        } catch (Exception ex) {
            mostrarError("Error al cargar selectores: " + ex.getMessage());
        }
    }

    private void cargarEstudiantesPorCurso() {
        try {
            cmbEstudiante.removeAllItems();
            Cursos c = (Cursos) cmbCurso.getSelectedItem();
            int idCurso = c != null ? c.getIdCurso() : 0;
            for (Estudiante e : convivenciaService.listarEstudiantesPorRolYCurso(rolAutenticado, idUsuarioAutenticado, idCurso)) {
                cmbEstudiante.addItem(e);
            }
        } catch (Exception ex) {
            mostrarError("Error al filtrar estudiantes del curso: " + ex.getMessage());
        }
    }

    private void cargarTabla(String filtro) {
        try {
            Estudiante estSel = (Estudiante) cmbEstudiante.getSelectedItem();
            Integer idEst = ("PADRE".equals(rolAutenticado) && estSel != null) ? estSel.getIdEstudiante() : null;
            List<Convivencia> lista = convivenciaService.listarConvivenciasPorRol(
                    rolAutenticado, idUsuarioAutenticado, idEst, filtro);
            modeloTabla.setRowCount(0);
            for (Convivencia c : lista) {
                modeloTabla.addRow(new Object[]{
                        c.getIdConvivencia(),
                        c.getNombreEstudiante() != null ? c.getNombreEstudiante() : "ID " + c.getIdEstudiante(),
                        c.getNombreDocente() != null ? c.getNombreDocente() : "ID " + c.getIdDocente(),
                        c.getFechaReporte() != null ? c.getFechaReporte().toString() : "",
                        c.getTipoFalta(),
                        c.getObservacion() != null ? c.getObservacion() : "",
                        c.getMedidaDisciplinaria() != null ? c.getMedidaDisciplinaria() : "",
                        c.getEstado()
                });
            }
        } catch (Exception ex) {
            mostrarError("Error al listar reportes: " + ex.getMessage());
        }
    }

    private void guardar() {
        try {
            Convivencia c = construirDesdeFormulario();
            convivenciaService.registrarConvivencia(c);
            mostrarMensaje("Reporte de convivencia registrado correctamente.");
            limpiarFormulario();
            cargarTabla(txtBuscar.getText().trim());
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void actualizar() {
        if (idConvivenciaSeleccionada <= 0) {
            mostrarError("Seleccione un reporte de la tabla.");
            return;
        }
        try {
            Convivencia c = construirDesdeFormulario();
            c.setIdConvivencia(idConvivenciaSeleccionada);
            convivenciaService.actualizarConvivencia(c);
            mostrarMensaje("Reporte actualizado correctamente.");
            limpiarFormulario();
            cargarTabla(txtBuscar.getText().trim());
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void eliminar() {
        if (idConvivenciaSeleccionada <= 0) {
            mostrarError("Seleccione un reporte de la tabla.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "¿Desea eliminar este reporte de convivencia?",
                "Confirmar operación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            convivenciaService.eliminarConvivencia(idConvivenciaSeleccionada);
            mostrarMensaje("Reporte eliminado correctamente.");
            limpiarFormulario();
            cargarTabla(txtBuscar.getText().trim());
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    private Convivencia construirDesdeFormulario() {
        Estudiante est = (Estudiante) cmbEstudiante.getSelectedItem();
        Docente doc = (Docente) cmbDocente.getSelectedItem();
        java.util.Date fechaSel = dateReporte.getDate();

        Convivencia c = new Convivencia();
        c.setIdEstudiante(est != null ? est.getIdEstudiante() : 0);
        c.setIdDocente(doc != null ? doc.getIdDocente() : 0);
        c.setFechaReporte(fechaSel != null ? new Date(fechaSel.getTime()) : null);
        c.setTipoFalta(String.valueOf(cmbTipoFalta.getSelectedItem()));
        c.setObservacion(txtObservacion.getText().trim());
        c.setMedidaDisciplinaria(txtMedida.getText().trim());
        c.setEstado(String.valueOf(cmbEstado.getSelectedItem()));
        return c;
    }

    private void seleccionarFila() {
        int viewRow = tabla.getSelectedRow();
        if (viewRow < 0) return;
        int row = tabla.convertRowIndexToModel(viewRow);

        idConvivenciaSeleccionada = Integer.parseInt(modeloTabla.getValueAt(row, 0).toString());
        String nombreEst = modeloTabla.getValueAt(row, 1).toString();
        String nombreDoc = modeloTabla.getValueAt(row, 2).toString();
        String fecha = modeloTabla.getValueAt(row, 3).toString();
        String falta = modeloTabla.getValueAt(row, 4).toString();
        String obs = modeloTabla.getValueAt(row, 5).toString();
        String medida = modeloTabla.getValueAt(row, 6).toString();
        String estado = modeloTabla.getValueAt(row, 7).toString();

        for (int i = 0; i < cmbEstudiante.getItemCount(); i++) {
            Estudiante e = cmbEstudiante.getItemAt(i);
            if ((e.getNombre() + " " + e.getApellido()).equalsIgnoreCase(nombreEst)) {
                cmbEstudiante.setSelectedIndex(i);
                break;
            }
        }
        for (int i = 0; i < cmbDocente.getItemCount(); i++) {
            Docente d = cmbDocente.getItemAt(i);
            if ((d.getNombre() + " " + d.getApellido()).equalsIgnoreCase(nombreDoc)) {
                cmbDocente.setSelectedIndex(i);
                break;
            }
        }
        if (!fecha.isEmpty()) {
            dateReporte.setDate(Date.valueOf(fecha));
        }
        cmbTipoFalta.setSelectedItem(falta);
        txtObservacion.setText(obs);
        txtMedida.setText(medida);
        cmbEstado.setSelectedItem(estado);

        btnGuardar.setEnabled(false);
        btnActualizar.setEnabled(true);
        btnEliminar.setEnabled(true);
    }

    private void limpiarFormulario() {
        idConvivenciaSeleccionada = -1;
        dateReporte.setDate(new java.util.Date());
        cmbTipoFalta.setSelectedIndex(0);
        cmbEstado.setSelectedIndex(0);
        txtObservacion.setText("");
        txtMedida.setText("");
        tabla.clearSelection();

        btnGuardar.setEnabled(true);
        btnActualizar.setEnabled(false);
        btnEliminar.setEnabled(false);
    }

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
