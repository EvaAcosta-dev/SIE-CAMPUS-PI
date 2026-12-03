package com.integrador.campus.view.Modulo;

import com.formdev.flatlaf.FlatClientProperties;
import com.integrador.campus.model.AnioLectivo;
import com.integrador.campus.model.Calificacion;
import com.integrador.campus.model.Cursos;
import com.integrador.campus.model.Estudiante;
import com.integrador.campus.model.Materia;
import com.integrador.campus.model.Periodo;
import com.integrador.campus.service.NotaService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;

/**
 * Vista del módulo de Notas / Calificaciones.
 * Implementa diseño en dos columnas, filtro en cascada (Curso -> Estudiantes),
 * JComboBox dinámico de Periodo y comunicación exclusiva con NotaService.
 */
public class NotasPanel extends JPanel {

    private final Color azulOscuro = new Color(25, 45, 80);
    private final Color fondo = new Color(245, 247, 251);

    private final NotaService notaService = new NotaService();
    private final int idUsuarioAutenticado;
    private final String rolAutenticado;
    private final boolean esSoloLectura;

    // Selectores y campos del formulario
    private final JComboBox<Cursos> cmbCurso;
    private final JComboBox<Estudiante> cmbEstudiante;
    private final JComboBox<Materia> cmbMateria;
    private final JComboBox<Periodo> cmbPeriodo;
    private final JComboBox<AnioLectivo> cmbAnioLectivo;
    private final JTextField txtNota;
    private final JTextField txtObservacion;

    // Botones de acción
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

    private int idCalificacionSeleccionada = -1;

    /**
     * Constructor por defecto para instanciación estándar.
     */
    public NotasPanel() {
        this(0, "ADMIN");
    }

    /**
     * Constructor que recibe el ID del usuario autenticado.
     */
    public NotasPanel(int idUsuarioAutenticado) {
        this(idUsuarioAutenticado, "ADMIN");
    }

    /**
     * Constructor que recibe el ID y rol del usuario autenticado para aplicar
     * permisos de solo lectura (ESTUDIANTE, PADRE) o filtro por carga académica (DOCENTE).
     */
    public NotasPanel(int idUsuarioAutenticado, String rolAutenticado) {
        this.idUsuarioAutenticado = idUsuarioAutenticado;
        this.rolAutenticado = rolAutenticado != null ? rolAutenticado.trim().toUpperCase() : "ADMIN";
        this.esSoloLectura = "ESTUDIANTE".equals(this.rolAutenticado) || "PADRE".equals(this.rolAutenticado);

        setLayout(new BorderLayout(15, 15));
        setBackground(fondo);
        setBorder(new EmptyBorder(15, 15, 15, 15));

        // ==================== PANEL IZQUIERDO: FORMULARIO ====================
        JPanel panelFormulario = new JPanel();
        panelFormulario.setLayout(new BoxLayout(panelFormulario, BoxLayout.Y_AXIS));
        panelFormulario.setBackground(Color.WHITE);
        panelFormulario.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel lblTitulo = new JLabel("Gestión de Notas");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setForeground(azulOscuro);
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDescripcion = new JLabel("Registra y actualiza calificaciones (0.0 - 5.0).");
        lblDescripcion.setForeground(new Color(110, 120, 135));
        lblDescripcion.setAlignmentX(Component.LEFT_ALIGNMENT);

        cmbCurso = crearCombo();
        cmbEstudiante = crearCombo();
        cmbMateria = crearCombo();
        cmbPeriodo = crearCombo();
        cmbAnioLectivo = crearCombo();
        cmbAnioLectivo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof AnioLectivo) {
                    AnioLectivo a = (AnioLectivo) value;
                    setText(a.getAnio() + " (" + a.getEstado() + ")");
                }
                return this;
            }
        });

        txtNota = crearCampo("Ej: 4.5");
        txtObservacion = crearCampo("Observación de desempeño (opcional)");

        btnGuardar = crearBoton("Guardar nota");
        btnActualizar = crearBoton("Actualizar");
        btnEliminar = crearBoton("Eliminar");
        btnLimpiar = crearBoton("Limpiar");

        panelFormulario.add(lblTitulo);
        panelFormulario.add(Box.createVerticalStrut(5));
        panelFormulario.add(lblDescripcion);
        panelFormulario.add(Box.createVerticalStrut(18));

        agregarCampo(panelFormulario, "Curso (filtra estudiantes)", cmbCurso);
        agregarCampo(panelFormulario, "Estudiante matriculado", cmbEstudiante);
        agregarCampo(panelFormulario, "Materia", cmbMateria);
        agregarCampo(panelFormulario, "Periodo académico", cmbPeriodo);
        agregarCampo(panelFormulario, "Año lectivo", cmbAnioLectivo);
        agregarCampo(panelFormulario, "Nota (0.0 a 5.0)", txtNota);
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

        JLabel lblLista = new JLabel("Calificaciones registradas");
        lblLista.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblLista.setForeground(azulOscuro);

        JPanel panelBusqueda = new JPanel(new BorderLayout(8, 0));
        panelBusqueda.setBackground(Color.WHITE);
        panelBusqueda.setBorder(new EmptyBorder(12, 12, 12, 12));

        txtBuscar = new JTextField();
        txtBuscar.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT,
                "Buscar por estudiante, materia, curso o periodo...");
        txtBuscar.putClientProperty(FlatClientProperties.STYLE, "showClearButton: true");

        btnBuscar = new JButton("Buscar");
        btnMostrarTodos = new JButton("Mostrar todos");

        JPanel accionesBusqueda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        accionesBusqueda.setOpaque(false);
        accionesBusqueda.add(btnBuscar);
        accionesBusqueda.add(btnMostrarTodos);

        panelBusqueda.add(txtBuscar, BorderLayout.CENTER);
        panelBusqueda.add(accionesBusqueda, BorderLayout.EAST);

        String[] columnas = {"ID", "Estudiante", "Materia", "Curso", "Nota", "Periodo", "Año", "Observación"};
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

        if (esSoloLectura) {
            aplicarModoSoloLectura();
        }

        configurarEventos();
        cargarCombosIniciales();
        cargarTabla("");
    }

    /**
     * Configura el panel izquierdo en modo consulta para los roles ESTUDIANTE y PADRE,
     * ocultando los controles de edición y manteniendo los filtros de Periodo, Año y Hijo.
     */
    private void aplicarModoSoloLectura() {
        cmbCurso.setVisible(false);
        cmbMateria.setVisible(false);
        txtNota.setVisible(false);
        txtObservacion.setVisible(false);
        btnGuardar.setVisible(false);
        btnActualizar.setVisible(false);
        btnEliminar.setVisible(false);
        btnLimpiar.setVisible(false);
        if ("ESTUDIANTE".equals(rolAutenticado)) {
            cmbEstudiante.setEnabled(false);
        }
    }

    /**
     * Configura los eventos de botones, filtro en cascada Curso -> Estudiantes y búsqueda.
     */
    private void configurarEventos() {
        // Cascada: al cambiar de curso, se listan automáticamente los estudiantes matriculados y materias del docente
        cmbCurso.addActionListener(e -> {
            cargarEstudiantesDelCursoSeleccionado();
            cargarMateriasDelCursoSeleccionado();
        });

        // Para ESTUDIANTE y PADRE: al cambiar hijo, año o periodo, refresca la tabla automáticamente
        cmbEstudiante.addActionListener(e -> {
            if (esSoloLectura) cargarTabla(txtBuscar.getText().trim());
        });
        cmbPeriodo.addActionListener(e -> {
            if (esSoloLectura) cargarTabla(txtBuscar.getText().trim());
        });
        cmbAnioLectivo.addActionListener(e -> {
            if (esSoloLectura) cargarTabla(txtBuscar.getText().trim());
        });

        btnGuardar.addActionListener(e -> guardar());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e -> eliminar());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnBuscar.addActionListener(e -> cargarTabla(txtBuscar.getText().trim()));
        btnMostrarTodos.addActionListener(e -> {
            txtBuscar.setText("");
            cargarCombosIniciales();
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
     * Carga cursos, materias, periodos y años lectivos según el rol del usuario autenticado.
     */
    private void cargarCombosIniciales() {
        try {
            cmbCurso.removeAllItems();
            for (Cursos c : notaService.listarCursosPorRol(rolAutenticado, idUsuarioAutenticado)) {
                cmbCurso.addItem(c);
            }

            cmbPeriodo.removeAllItems();
            for (Periodo p : notaService.listarPeriodos()) {
                cmbPeriodo.addItem(p);
            }

            cmbAnioLectivo.removeAllItems();
            for (AnioLectivo a : notaService.listarAniosLectivos()) {
                cmbAnioLectivo.addItem(a);
            }

            cargarEstudiantesDelCursoSeleccionado();
            cargarMateriasDelCursoSeleccionado();
        } catch (Exception ex) {
            mostrarError("Error al cargar selectores: " + ex.getMessage());
        }
    }

    /**
     * Consulta los estudiantes según el rol y el curso seleccionado.
     */
    private void cargarEstudiantesDelCursoSeleccionado() {
        try {
            cmbEstudiante.removeAllItems();
            Cursos curso = (Cursos) cmbCurso.getSelectedItem();
            int idCurso = curso != null ? curso.getIdCurso() : 0;
            List<Estudiante> estudiantes = notaService.listarEstudiantesPorRolYCurso(
                    rolAutenticado, idUsuarioAutenticado, idCurso);
            for (Estudiante est : estudiantes) {
                cmbEstudiante.addItem(est);
            }
        } catch (Exception ex) {
            mostrarError("Error al filtrar estudiantes: " + ex.getMessage());
        }
    }

    /**
     * Carga las materias asignadas al docente en el curso seleccionado (o todas para Admin).
     */
    private void cargarMateriasDelCursoSeleccionado() {
        try {
            cmbMateria.removeAllItems();
            Cursos curso = (Cursos) cmbCurso.getSelectedItem();
            int idCurso = curso != null ? curso.getIdCurso() : 0;
            for (Materia m : notaService.listarMateriasPorRolYCurso(rolAutenticado, idUsuarioAutenticado, idCurso)) {
                cmbMateria.addItem(m);
            }
        } catch (Exception ex) {
            mostrarError("Error al filtrar materias: " + ex.getMessage());
        }
    }

    private void cargarTabla(String filtro) {
        try {
            Estudiante estSel = (Estudiante) cmbEstudiante.getSelectedItem();
            AnioLectivo anioSel = (AnioLectivo) cmbAnioLectivo.getSelectedItem();
            Periodo perSel = (Periodo) cmbPeriodo.getSelectedItem();

            Integer idEst = (esSoloLectura && estSel != null) ? estSel.getIdEstudiante() : null;
            Integer anio = (esSoloLectura && anioSel != null) ? anioSel.getAnio() : null;
            String periodo = (esSoloLectura && perSel != null) ? perSel.getNombrePeriodo() : null;

            List<Calificacion> lista = notaService.listarCalificacionesPorRol(
                    rolAutenticado, idUsuarioAutenticado, idEst, null, anio, periodo, filtro);
            modeloTabla.setRowCount(0);
            for (Calificacion c : lista) {
                modeloTabla.addRow(new Object[]{
                        c.getIdCalificacion(),
                        c.getNombreEstudiante() != null ? c.getNombreEstudiante() : "ID " + c.getIdEstudiante(),
                        c.getNombreMateria() != null ? c.getNombreMateria() : "ID " + c.getIdMateria(),
                        c.getNombreCurso() != null ? c.getNombreCurso() : "ID " + c.getIdCurso(),
                        c.getNota(),
                        c.getPeriodo(),
                        c.getAnioLectivo(),
                        c.getObservacion() != null ? c.getObservacion() : ""
                });
            }
        } catch (Exception ex) {
            mostrarError("Error al listar calificaciones: " + ex.getMessage());
        }
    }

    private void guardar() {
        try {
            Calificacion cal = construirDesdeFormulario();
            notaService.registrarCalificacion(cal);
            mostrarMensaje("Calificación registrada correctamente.");
            limpiarFormulario();
            cargarTabla(txtBuscar.getText().trim());
        } catch (NumberFormatException nfe) {
            mostrarError("Ingrese una nota numérica válida (ej: 4.5).");
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void actualizar() {
        if (idCalificacionSeleccionada <= 0) {
            mostrarError("Seleccione una calificación de la tabla.");
            return;
        }
        try {
            Calificacion cal = construirDesdeFormulario();
            cal.setIdCalificacion(idCalificacionSeleccionada);
            notaService.actualizarCalificacion(cal);
            mostrarMensaje("Calificación actualizada correctamente.");
            limpiarFormulario();
            cargarTabla(txtBuscar.getText().trim());
        } catch (NumberFormatException nfe) {
            mostrarError("Ingrese una nota numérica válida.");
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void eliminar() {
        if (idCalificacionSeleccionada <= 0) {
            mostrarError("Seleccione una calificación de la tabla.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "¿Desea eliminar la calificación seleccionada?",
                "Confirmar operación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            notaService.eliminarCalificacion(idCalificacionSeleccionada);
            mostrarMensaje("Calificación eliminada correctamente.");
            limpiarFormulario();
            cargarTabla(txtBuscar.getText().trim());
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    private Calificacion construirDesdeFormulario() {
        Cursos cur = (Cursos) cmbCurso.getSelectedItem();
        Estudiante est = (Estudiante) cmbEstudiante.getSelectedItem();
        Materia mat = (Materia) cmbMateria.getSelectedItem();
        Periodo per = (Periodo) cmbPeriodo.getSelectedItem();
        AnioLectivo anio = (AnioLectivo) cmbAnioLectivo.getSelectedItem();

        Calificacion cal = new Calificacion();
        cal.setIdCurso(cur != null ? cur.getIdCurso() : 0);
        cal.setIdEstudiante(est != null ? est.getIdEstudiante() : 0);
        cal.setIdMateria(mat != null ? mat.getIdMateria() : 0);
        cal.setPeriodo(per != null ? per.getNombrePeriodo() : "");
        cal.setAnioLectivo(anio != null ? anio.getAnio() : 0);
        cal.setNota(Double.parseDouble(txtNota.getText().trim()));
        cal.setObservacion(txtObservacion.getText().trim());
        return cal;
    }

    private void seleccionarFila() {
        int viewRow = tabla.getSelectedRow();
        if (viewRow < 0) return;
        int row = tabla.convertRowIndexToModel(viewRow);

        idCalificacionSeleccionada = Integer.parseInt(modeloTabla.getValueAt(row, 0).toString());
        String nombreEst = modeloTabla.getValueAt(row, 1).toString();
        String nombreMat = modeloTabla.getValueAt(row, 2).toString();
        String nombreCur = modeloTabla.getValueAt(row, 3).toString();
        String nota = modeloTabla.getValueAt(row, 4).toString();
        String periodo = modeloTabla.getValueAt(row, 5).toString();
        int anio = Integer.parseInt(modeloTabla.getValueAt(row, 6).toString());
        String obs = modeloTabla.getValueAt(row, 7).toString();

        for (int i = 0; i < cmbCurso.getItemCount(); i++) {
            if (cmbCurso.getItemAt(i).getNombreCurso().equalsIgnoreCase(nombreCur)) {
                cmbCurso.setSelectedIndex(i);
                break;
            }
        }
        for (int i = 0; i < cmbEstudiante.getItemCount(); i++) {
            Estudiante e = cmbEstudiante.getItemAt(i);
            if ((e.getNombre() + " " + e.getApellido()).equalsIgnoreCase(nombreEst)) {
                cmbEstudiante.setSelectedIndex(i);
                break;
            }
        }
        for (int i = 0; i < cmbMateria.getItemCount(); i++) {
            if (cmbMateria.getItemAt(i).getNombreMateria().equalsIgnoreCase(nombreMat)) {
                cmbMateria.setSelectedIndex(i);
                break;
            }
        }
        for (int i = 0; i < cmbPeriodo.getItemCount(); i++) {
            if (cmbPeriodo.getItemAt(i).getNombrePeriodo().equalsIgnoreCase(periodo)) {
                cmbPeriodo.setSelectedIndex(i);
                break;
            }
        }
        for (int i = 0; i < cmbAnioLectivo.getItemCount(); i++) {
            if (cmbAnioLectivo.getItemAt(i).getAnio() == anio) {
                cmbAnioLectivo.setSelectedIndex(i);
                break;
            }
        }

        txtNota.setText(nota);
        txtObservacion.setText(obs);

        btnGuardar.setEnabled(false);
        btnActualizar.setEnabled(true);
        btnEliminar.setEnabled(true);
    }

    private void limpiarFormulario() {
        idCalificacionSeleccionada = -1;
        txtNota.setText("");
        txtObservacion.setText("");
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
