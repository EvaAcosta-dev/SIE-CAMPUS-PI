package com.integrador.campus.view.Modulo;

import com.formdev.flatlaf.FlatClientProperties;
import com.integrador.campus.model.Asistencia;
import com.integrador.campus.model.Cursos;
import com.integrador.campus.model.Estudiante;
import com.integrador.campus.model.Materia;
import com.integrador.campus.service.AsistenciaService;
import com.toedter.calendar.JDateChooser;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.Date;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Vista del módulo de Registro de Asistencia.
 * Diseñada siguiendo la referencia visual solicitada (panel izquierdo de filtros en cascada,
 * panel derecho con planilla interactiva P / A / T y observación por estudiante, y botones inferiores)
 * comunicándose exclusivamente con AsistenciaService.
 */
public class AsistenciaPanel extends JPanel {

    private final Color azulOscuro = new Color(25, 45, 80);
    private final Color azulTabla = new Color(18, 97, 160);
    private final Color fondo = new Color(245, 247, 251);

    private final AsistenciaService asistenciaService = new AsistenciaService();
    private final int idUsuarioAutenticado;
    private final String rolAutenticado;

    // Controles de filtro izquierdo
    private final JComboBox<Cursos> cmbCurso;
    private final JComboBox<Materia> cmbMateria;
    private final JDateChooser dateFecha;
    private final JTextField txtBuscarEstudiante;
    private final JComboBox<String> cmbFiltroEstado;

    // Tabla de planilla derecha
    private final JTable tabla;
    private final PlanillaTableModel modeloPlanilla;

    // Botones inferiores
    private final JButton btnRegistrarAsistencia;
    private final JButton btnCancelar;

    // Lista en memoria de filas mostradas actualmente
    private List<FilaPlanilla> filasActuales = new ArrayList<>();

    /**
     * Representa una fila editable de la planilla de asistencia.
     */
    private static class FilaPlanilla {
        final int idEstudiante;
        final String nombreEstudiante;
        String estado; // PRESENTE, AUSENTE, JUSTIFICADA
        String observacion;

        FilaPlanilla(int idEstudiante, String nombreEstudiante, String estado, String observacion) {
            this.idEstudiante = idEstudiante;
            this.nombreEstudiante = nombreEstudiante;
            this.estado = estado;
            this.observacion = observacion;
        }
    }

    /**
     * Constructor por defecto.
     */
    public AsistenciaPanel() {
        this(0, "ADMIN");
    }

    /**
     * Constructor principal: construye la interfaz de dos columnas acorde a la imagen de referencia
     * y conecta todos los eventos hacia AsistenciaService filtrando cursos según el rol.
     */
    public AsistenciaPanel(int idUsuarioAutenticado, String rolAutenticado) {
        this.idUsuarioAutenticado = idUsuarioAutenticado;
        this.rolAutenticado = rolAutenticado != null ? rolAutenticado.trim().toUpperCase() : "ADMIN";
        setLayout(new BorderLayout(15, 15));
        setBackground(fondo);
        setBorder(new EmptyBorder(15, 15, 15, 15));

        // ==================== ENCABEZADO ====================
        JLabel lblTitulo = new JLabel("REGISTRO DE ASISTENCIA");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(azulOscuro);
        add(lblTitulo, BorderLayout.NORTH);

        // ==================== TARJETA CENTRAL DE DOS COLUMNAS ====================
        JPanel tarjetaCentral = new JPanel(new BorderLayout(20, 0));
        tarjetaCentral.setBackground(Color.WHITE);
        tarjetaCentral.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 238)),
                new EmptyBorder(20, 20, 20, 20)
        ));

        // --- COLUMNA IZQUIERDA: FILTROS Y CASCADA ---
        JPanel panelFiltros = new JPanel();
        panelFiltros.setLayout(new BoxLayout(panelFiltros, BoxLayout.Y_AXIS));
        panelFiltros.setBackground(Color.WHITE);
        panelFiltros.setPreferredSize(new Dimension(280, 0));
        panelFiltros.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(225, 230, 238)),
                new EmptyBorder(0, 0, 0, 20)
        ));

        cmbCurso = crearCombo();
        cmbMateria = crearCombo();

        dateFecha = new JDateChooser(new java.util.Date());
        dateFecha.setDateFormatString("dd/MM/yyyy");
        configurarCampo(dateFecha);

        txtBuscarEstudiante = new JTextField();
        txtBuscarEstudiante.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Buscar estudiante...");
        txtBuscarEstudiante.putClientProperty(FlatClientProperties.STYLE, "showClearButton: true");
        configurarCampo(txtBuscarEstudiante);

        cmbFiltroEstado = new JComboBox<>(new String[]{"Todos", "PRESENTE", "AUSENTE", "JUSTIFICADA"});
        configurarCampo(cmbFiltroEstado);

        agregarCampo(panelFiltros, "Curso:", cmbCurso);
        agregarCampo(panelFiltros, "Materia:", cmbMateria);
        agregarCampo(panelFiltros, "Fecha:", dateFecha);
        agregarCampo(panelFiltros, "Buscar Estudiante:", txtBuscarEstudiante);
        agregarCampo(panelFiltros, "Filtrar por estado:", cmbFiltroEstado);
        panelFiltros.add(Box.createVerticalGlue());

        // --- COLUMNA DERECHA: TABLA INTERACTIVA DE ASISTENCIA ---
        modeloPlanilla = new PlanillaTableModel();
        tabla = new JTable(modeloPlanilla);
        tabla.setRowHeight(42);
        tabla.setFillsViewportHeight(true);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getTableHeader().setBackground(azulTabla);
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabla.setShowVerticalLines(true);
        tabla.setGridColor(new Color(230, 235, 242));

        // Configurar renderizador y editor personalizado para la columna Asistencia (P / A / T)
        tabla.getColumnModel().getColumn(1).setCellRenderer(new AsistenciaBotonesRenderer());
        tabla.getColumnModel().getColumn(1).setCellEditor(new AsistenciaBotonesEditor());
        tabla.getColumnModel().getColumn(0).setPreferredWidth(240);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(210);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(250);

        JScrollPane scrollTabla = new JScrollPane(tabla);
        scrollTabla.setBorder(BorderFactory.createLineBorder(new Color(225, 230, 238)));
        scrollTabla.getViewport().setBackground(new Color(242, 247, 253));

        tarjetaCentral.add(panelFiltros, BorderLayout.WEST);
        tarjetaCentral.add(scrollTabla, BorderLayout.CENTER);
        add(tarjetaCentral, BorderLayout.CENTER);

        // ==================== BOTONES INFERIORES ====================
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 5));
        panelBotones.setOpaque(false);

        btnRegistrarAsistencia = crearBoton("REGISTRAR ASISTENCIA", azulTabla);
        btnRegistrarAsistencia.setPreferredSize(new Dimension(210, 40));

        btnCancelar = crearBoton("CANCELAR", new Color(95, 118, 145));
        btnCancelar.setPreferredSize(new Dimension(130, 40));

        panelBotones.add(btnRegistrarAsistencia);
        panelBotones.add(btnCancelar);
        add(panelBotones, BorderLayout.SOUTH);

        if ("PADRE".equals(this.rolAutenticado) || "ESTUDIANTE".equals(this.rolAutenticado)) {
            btnRegistrarAsistencia.setVisible(false);
            btnCancelar.setVisible(false);
        }

        configurarEventos();
        cargarCombos();
    }

    /**
     * Registra eventos de cascada (Curso -> Estudiantes), filtros en tiempo real y guardado masivo.
     */
    private void configurarEventos() {
        cmbCurso.addActionListener(e -> cargarPlanillaEstudiantes());
        cmbMateria.addActionListener(e -> cargarPlanillaEstudiantes());
        dateFecha.addPropertyChangeListener("date", evt -> cargarPlanillaEstudiantes());
        cmbFiltroEstado.addActionListener(e -> cargarPlanillaEstudiantes());

        txtBuscarEstudiante.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                cargarPlanillaEstudiantes();
            }
        });

        btnRegistrarAsistencia.addActionListener(e -> registrarAsistenciaMasiva());
        btnCancelar.addActionListener(e -> {
            txtBuscarEstudiante.setText("");
            cmbFiltroEstado.setSelectedIndex(0);
            cargarPlanillaEstudiantes();
        });
    }

    /**
     * Carga cursos y materias desde AsistenciaService al iniciar la vista.
     */
    private void cargarCombos() {
        try {
            cmbCurso.removeAllItems();
            for (Cursos curso : asistenciaService.listarCursosPorRol(rolAutenticado, idUsuarioAutenticado)) {
                cmbCurso.addItem(curso);
            }
        } catch (Exception ex) {
            mostrarError("Error al cargar cursos: " + ex.getMessage());
        }

        cmbMateria.removeAllItems();
        for (Materia materia : asistenciaService.listarMaterias()) {
            cmbMateria.addItem(materia);
        }

        cargarPlanillaEstudiantes();
    }

    /**
     * Implementa el filtro en cascada Curso -> Estudiantes:
     * consulta los estudiantes matriculados en el curso, verifica si ya existe asistencia
     * para la materia/fecha seleccionada y aplica filtros de texto y estado.
     */
    private void cargarPlanillaEstudiantes() {
        try {
            if (tabla.isEditing()) {
                tabla.getCellEditor().stopCellEditing();
            }

            Cursos curso = (Cursos) cmbCurso.getSelectedItem();
            Materia materia = (Materia) cmbMateria.getSelectedItem();
            java.util.Date fechaUtil = dateFecha.getDate();

            if (curso == null || materia == null || fechaUtil == null) {
                filasActuales = new ArrayList<>();
                modeloPlanilla.fireTableDataChanged();
                return;
            }

            Date fechaSql = new Date(fechaUtil.getTime());
            List<Estudiante> estudiantes = asistenciaService.listarEstudiantesPorRolYCurso(
                    rolAutenticado, idUsuarioAutenticado, curso.getIdCurso());
            List<Asistencia> guardadas = asistenciaService.consultarPlanilla(
                    curso.getIdCurso(), materia.getIdMateria(), fechaSql, "Todos", "");

            Map<Integer, Asistencia> mapaGuardadas = new HashMap<>();
            for (Asistencia asis : guardadas) {
                mapaGuardadas.put(asis.getIdEstudiante(), asis);
            }

            String textoBus = txtBuscarEstudiante.getText().trim().toLowerCase();
            String estadoFiltro = String.valueOf(cmbFiltroEstado.getSelectedItem());

            List<FilaPlanilla> nuevasFilas = new ArrayList<>();
            for (Estudiante est : estudiantes) {
                String nombreCompleto = est.getNombre() + " " + est.getApellido();
                if (!textoBus.isEmpty() && !nombreCompleto.toLowerCase().contains(textoBus)) {
                    continue;
                }

                Asistencia previa = mapaGuardadas.get(est.getIdEstudiante());
                String estado = previa != null ? previa.getEstado() : "PRESENTE";
                String obs = previa != null && previa.getObservacion() != null ? previa.getObservacion() : "";

                if (!"Todos".equalsIgnoreCase(estadoFiltro) && !estado.equalsIgnoreCase(estadoFiltro)) {
                    continue;
                }

                nuevasFilas.add(new FilaPlanilla(est.getIdEstudiante(), nombreCompleto, estado, obs));
            }

            this.filasActuales = nuevasFilas;
            modeloPlanilla.fireTableDataChanged();
        } catch (Exception ex) {
            mostrarError("Error al cargar planilla de asistencia: " + ex.getMessage());
        }
    }

    /**
     * Recopila las filas de la planilla y las envía en lote a AsistenciaService.
     */
    private void registrarAsistenciaMasiva() {
        try {
            if (tabla.isEditing()) {
                tabla.getCellEditor().stopCellEditing();
            }

            Cursos curso = (Cursos) cmbCurso.getSelectedItem();
            Materia materia = (Materia) cmbMateria.getSelectedItem();
            java.util.Date fechaUtil = dateFecha.getDate();

            if (curso == null || materia == null || fechaUtil == null) {
                mostrarError("Debe seleccionar curso, materia y fecha válidos.");
                return;
            }

            Date fechaSql = new Date(fechaUtil.getTime());
            List<Asistencia> registros = new ArrayList<>();

            for (FilaPlanilla fila : filasActuales) {
                Asistencia asist = new Asistencia();
                asist.setIdEstudiante(fila.idEstudiante);
                asist.setIdMateria(materia.getIdMateria());
                asist.setIdCurso(curso.getIdCurso());
                asist.setFechaClase(fechaSql);
                asist.setEstado(fila.estado);
                asist.setObservacion(fila.observacion);
                registros.add(asist);
            }

            asistenciaService.registrarAsistenciaMasiva(registros);
            JOptionPane.showMessageDialog(this, "Asistencia registrada correctamente para " + registros.size() + " estudiante(s).",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    // ==================== MODELO Y RENDERIZADOR DE LA TABLA ====================

    private class PlanillaTableModel extends AbstractTableModel {
        private final String[] columnas = {"Estudiante", "Asistencia", "Observación"};

        @Override
        public int getRowCount() { return filasActuales.size(); }

        @Override
        public int getColumnCount() { return columnas.length; }

        @Override
        public String getColumnName(int column) { return columnas[column]; }

        @Override
        public boolean isCellEditable(int rowIndex, int columnIndex) {
            if ("PADRE".equals(rolAutenticado) || "ESTUDIANTE".equals(rolAutenticado)) {
                return false;
            }
            return columnIndex == 1 || columnIndex == 2;
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            FilaPlanilla f = filasActuales.get(rowIndex);
            switch (columnIndex) {
                case 0: return f.nombreEstudiante;
                case 1: return f.estado;
                case 2: return f.observacion;
                default: return "";
            }
        }

        @Override
        public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
            FilaPlanilla f = filasActuales.get(rowIndex);
            if (columnIndex == 1 && aValue != null) {
                f.estado = aValue.toString();
            } else if (columnIndex == 2) {
                f.observacion = aValue != null ? aValue.toString() : "";
            }
            fireTableCellUpdated(rowIndex, columnIndex);
        }
    }

    /**
     * Renderiza los botones de estado P (Presente), A (Ausente) y T (Justificada/Tardanza)
     * con los colores verde, rojo y amarillo de la imagen de referencia.
     */
    private static class PanelEstadoCelda extends JPanel {
        final JToggleButton btnP = crearToggle("✓ P", new Color(34, 150, 65));
        final JToggleButton btnA = crearToggle("✕ A", new Color(215, 45, 55));
        final JToggleButton btnT = crearToggle("— T", new Color(220, 170, 20));
        final ButtonGroup grupo = new ButtonGroup();

        PanelEstadoCelda() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 8, 5));
            setOpaque(true);
            grupo.add(btnP);
            grupo.add(btnA);
            grupo.add(btnT);
            add(btnP);
            add(btnA);
            add(btnT);
        }

        void setEstado(String estado) {
            btnP.setSelected("PRESENTE".equals(estado));
            btnA.setSelected("AUSENTE".equals(estado));
            btnT.setSelected("JUSTIFICADA".equals(estado));
            actualizarEstilos();
        }

        String getEstado() {
            if (btnA.isSelected()) return "AUSENTE";
            if (btnT.isSelected()) return "JUSTIFICADA";
            return "PRESENTE";
        }

        void actualizarEstilos() {
            estilizar(btnP, new Color(34, 150, 65));
            estilizar(btnA, new Color(215, 45, 55));
            estilizar(btnT, new Color(220, 170, 20));
        }

        private void estilizar(JToggleButton btn, Color colorActivo) {
            if (btn.isSelected()) {
                btn.setBackground(colorActivo);
                btn.setForeground(Color.WHITE);
            } else {
                btn.setBackground(new Color(240, 243, 248));
                btn.setForeground(new Color(70, 80, 95));
            }
        }

        private JToggleButton crearToggle(String texto, Color color) {
            JToggleButton btn = new JToggleButton(texto);
            btn.setFocusPainted(false);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
            btn.setMargin(new Insets(2, 8, 2, 8));
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            return btn;
        }
    }

    private class AsistenciaBotonesRenderer extends PanelEstadoCelda implements TableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
            setEstado(value != null ? value.toString() : "PRESENTE");
            return this;
        }
    }

    private class AsistenciaBotonesEditor extends AbstractCellEditor implements TableCellEditor {
        private final PanelEstadoCelda panel = new PanelEstadoCelda();

        AsistenciaBotonesEditor() {
            panel.btnP.addActionListener(e -> { panel.actualizarEstilos(); stopCellEditing(); });
            panel.btnA.addActionListener(e -> { panel.actualizarEstilos(); stopCellEditing(); });
            panel.btnT.addActionListener(e -> { panel.actualizarEstilos(); stopCellEditing(); });
        }

        @Override
        public Object getCellEditorValue() {
            return panel.getEstado();
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            panel.setBackground(Color.WHITE);
            panel.setEstado(value != null ? value.toString() : "PRESENTE");
            return panel;
        }
    }

    // ==================== AUXILIARES ====================

    private <T> JComboBox<T> crearCombo() {
        JComboBox<T> combo = new JComboBox<>();
        configurarCampo(combo);
        return combo;
    }

    private void configurarCampo(JComponent campo) {
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
    }

    private JButton crearBoton(String texto, Color bg) {
        JButton boton = new JButton(texto);
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setBackground(bg);
        boton.setForeground(Color.WHITE);
        boton.putClientProperty(FlatClientProperties.STYLE, "buttonType: bold");
        return boton;
    }

    private void agregarCampo(JPanel panel, String etiqueta, JComponent campo) {
        JLabel label = new JLabel(etiqueta);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(new Color(60, 70, 85));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
        panel.add(campo);
        panel.add(Box.createVerticalStrut(12));
    }

    private void mostrarError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
