package com.integrador.campus.view.Modulo;

import com.formdev.flatlaf.FlatClientProperties;
import com.integrador.campus.model.AnioLectivo;
import com.integrador.campus.model.Boletin;
import com.integrador.campus.model.Cursos;
import com.integrador.campus.model.Estudiante;
import com.integrador.campus.model.Periodo;
import com.integrador.campus.service.BoletinService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;
import java.util.List;

/**
 * Vista del módulo de Boletines Académicos.
 * Permite generar consolidados de notas, gestionar estados, filtrar en cascada (Curso -> Estudiante)
 * y exportar el boletín oficial en formato PDF mediante BoletinService.
 */
public class BoletinesPanel extends JPanel {

    private final Color azulOscuro = new Color(25, 45, 80);
    private final Color fondo = new Color(245, 247, 251);

    private final BoletinService boletinService = new BoletinService();
    private final int idUsuarioAutenticado;
    private final int idRolAutenticado;
    private final String rolAutenticado;
    private final boolean esSoloLectura;

    // Selectores del formulario
    private final JComboBox<Cursos> cmbCurso;
    private final JComboBox<Estudiante> cmbEstudiante;
    private final JComboBox<AnioLectivo> cmbAnioLectivo;
    private final JComboBox<Periodo> cmbPeriodo;
    private final JComboBox<String> cmbEstado;

    // Botones de acción
    private final JButton btnGenerar;
    private final JButton btnExportarPdf;
    private final JButton btnCambiarEstado;
    private final JButton btnEliminar;
    private final JButton btnLimpiar;

    // Búsqueda y tabla
    private final JTextField txtBuscar;
    private final JButton btnBuscar;
    private final JButton btnMostrarTodos;
    private final JTable tabla;
    private final DefaultTableModel modeloTabla;

    private int idBoletinSeleccionado = -1;

    /**
     * Constructor por defecto.
     */
    public BoletinesPanel() {
        this(0, 0, "ADMIN");
    }

    /**
     * Constructor que recibe usuario, idRol y nombre de rol para aplicar reglas
     * de solo lectura con descarga de PDF (ESTUDIANTE, PADRE) o filtro docente.
     */
    public BoletinesPanel(int idUsuarioAutenticado, int idRolAutenticado, String rolAutenticado) {
        this.idUsuarioAutenticado = idUsuarioAutenticado;
        this.idRolAutenticado = idRolAutenticado;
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

        JLabel lblTitulo = new JLabel("Gestión de Boletines");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setForeground(azulOscuro);
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDescripcion = new JLabel("Genera consolidados y exporta boletines en PDF.");
        lblDescripcion.setForeground(new Color(110, 120, 135));
        lblDescripcion.setAlignmentX(Component.LEFT_ALIGNMENT);

        cmbCurso = crearCombo();
        cmbEstudiante = crearCombo();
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
        cmbPeriodo = crearCombo();
        cmbEstado = new JComboBox<>(new String[]{"GENERADO", "EN_REVISION", "PUBLICADO", "ARCHIVADO"});
        configurarCampo(cmbEstado);

        btnGenerar = crearBoton("Generar boletín");
        btnExportarPdf = crearBoton("Exportar PDF");
        btnExportarPdf.setBackground(new Color(30, 110, 70));
        btnCambiarEstado = crearBoton("Cambiar estado");
        btnEliminar = crearBoton("Eliminar");
        btnLimpiar = crearBoton("Limpiar");

        panelFormulario.add(lblTitulo);
        panelFormulario.add(Box.createVerticalStrut(5));
        panelFormulario.add(lblDescripcion);
        panelFormulario.add(Box.createVerticalStrut(18));

        agregarCampo(panelFormulario, "Curso (filtra estudiantes)", cmbCurso);
        agregarCampo(panelFormulario, "Estudiante", cmbEstudiante);
        agregarCampo(panelFormulario, "Año lectivo", cmbAnioLectivo);
        agregarCampo(panelFormulario, "Periodo académico", cmbPeriodo);
        agregarCampo(panelFormulario, "Estado del boletín", cmbEstado);

        btnGenerar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnGenerar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        panelFormulario.add(btnGenerar);
        panelFormulario.add(Box.createVerticalStrut(8));

        btnExportarPdf.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnExportarPdf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        panelFormulario.add(btnExportarPdf);
        panelFormulario.add(Box.createVerticalStrut(8));

        JPanel panelSecundarios = new JPanel(new GridLayout(0, 2, 8, 8));
        panelSecundarios.setOpaque(false);
        panelSecundarios.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelSecundarios.add(btnCambiarEstado);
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

        JLabel lblLista = new JLabel("Boletines generados");
        lblLista.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblLista.setForeground(azulOscuro);

        JPanel panelBusqueda = new JPanel(new BorderLayout(8, 0));
        panelBusqueda.setBackground(Color.WHITE);
        panelBusqueda.setBorder(new EmptyBorder(12, 12, 12, 12));

        txtBuscar = new JTextField();
        txtBuscar.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT,
                "Buscar por estudiante, curso, periodo o estado...");
        txtBuscar.putClientProperty(FlatClientProperties.STYLE, "showClearButton: true");

        btnBuscar = new JButton("Buscar");
        btnMostrarTodos = new JButton("Mostrar todos");

        JPanel accionesBusqueda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        accionesBusqueda.setOpaque(false);
        accionesBusqueda.add(btnBuscar);
        accionesBusqueda.add(btnMostrarTodos);

        panelBusqueda.add(txtBuscar, BorderLayout.CENTER);
        panelBusqueda.add(accionesBusqueda, BorderLayout.EAST);

        String[] columnas = {"ID", "Estudiante", "Curso", "Año", "Periodo", "Promedio", "Aprob.", "Reprob.", "Estado"};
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

        btnCambiarEstado.setEnabled(false);
        btnEliminar.setEnabled(false);

        if (esSoloLectura) {
            aplicarModoSoloLectura();
        }

        configurarEventos();
        cargarCombos();
        cargarTabla("");
    }

    /**
     * Oculta las acciones administrativas para ESTUDIANTE y PADRE,
     * manteniendo habilitada la descarga del boletín en PDF.
     */
    private void aplicarModoSoloLectura() {
        cmbCurso.setVisible(false);
        cmbEstado.setVisible(false);
        btnGenerar.setVisible(false);
        btnCambiarEstado.setVisible(false);
        btnEliminar.setVisible(false);
        btnLimpiar.setVisible(false);
        if ("ESTUDIANTE".equals(rolAutenticado)) {
            cmbEstudiante.setEnabled(false);
        }
    }

    private void configurarEventos() {
        cmbCurso.addActionListener(e -> cargarEstudiantesDelCurso());

        btnGenerar.addActionListener(e -> generarBoletin());
        btnExportarPdf.addActionListener(e -> exportarPdf());
        btnCambiarEstado.addActionListener(e -> cambiarEstado());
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
            for (Cursos c : boletinService.listarCursosPorRol(rolAutenticado, idUsuarioAutenticado)) {
                cmbCurso.addItem(c);
            }
            cmbAnioLectivo.removeAllItems();
            for (AnioLectivo a : boletinService.listarAniosLectivos()) {
                cmbAnioLectivo.addItem(a);
            }
            cmbPeriodo.removeAllItems();
            for (Periodo p : boletinService.listarPeriodos()) {
                cmbPeriodo.addItem(p);
            }
            cargarEstudiantesDelCurso();
        } catch (Exception ex) {
            mostrarError("Error al cargar selectores: " + ex.getMessage());
        }
    }

    private void cargarEstudiantesDelCurso() {
        try {
            cmbEstudiante.removeAllItems();
            Cursos curso = (Cursos) cmbCurso.getSelectedItem();
            int idCurso = curso != null ? curso.getIdCurso() : 0;
            for (Estudiante e : boletinService.listarEstudiantesPorRolYCurso(rolAutenticado, idUsuarioAutenticado, idCurso)) {
                cmbEstudiante.addItem(e);
            }
        } catch (Exception ex) {
            mostrarError("Error al filtrar estudiantes: " + ex.getMessage());
        }
    }

    private void cargarTabla(String filtro) {
        try {
            Estudiante estSel = (Estudiante) cmbEstudiante.getSelectedItem();
            Integer idEst = (esSoloLectura && estSel != null) ? estSel.getIdEstudiante() : null;
            List<Boletin> lista = boletinService.listarBoletinesPorRol(
                    rolAutenticado, idUsuarioAutenticado, idEst, filtro);
            modeloTabla.setRowCount(0);
            for (Boletin b : lista) {
                modeloTabla.addRow(new Object[]{
                        b.getIdBoletin(),
                        b.getNombreEstudiante() != null ? b.getNombreEstudiante() : "ID " + b.getIdEstudiante(),
                        b.getNombreCurso() != null ? b.getNombreCurso() : "ID " + b.getIdCurso(),
                        b.getAnioLectivo(),
                        b.getPeriodo(),
                        b.getPromedioGeneral(),
                        b.getAprobadas(),
                        b.getReprobadas(),
                        b.getEstadoBoletin()
                });
            }
        } catch (Exception ex) {
            mostrarError("Error al listar boletines: " + ex.getMessage());
        }
    }

    /**
     * Genera el boletín calculando promedio y aprobadas/reprobadas mediante BoletinService.
     */
    private void generarBoletin() {
        try {
            Cursos cur = (Cursos) cmbCurso.getSelectedItem();
            Estudiante est = (Estudiante) cmbEstudiante.getSelectedItem();
            AnioLectivo anio = (AnioLectivo) cmbAnioLectivo.getSelectedItem();
            Periodo per = (Periodo) cmbPeriodo.getSelectedItem();

            Boletin generado = boletinService.generarBoletin(
                    idUsuarioAutenticado,
                    idRolAutenticado,
                    est != null ? est.getIdEstudiante() : 0,
                    cur != null ? cur.getIdCurso() : 0,
                    anio != null ? anio.getAnio() : 0,
                    per != null ? per.getNombrePeriodo() : ""
            );

            mostrarMensaje(String.format("Boletín generado correctamente.\nPromedio: %.2f | Aprobadas: %d | Reprobadas: %d",
                    generado.getPromedioGeneral(), generado.getAprobadas(), generado.getReprobadas()));
            cargarTabla(txtBuscar.getText().trim());
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    /**
     * Permite elegir la ubicación y descargar el boletín en formato PDF.
     */
    private void exportarPdf() {
        try {
            Cursos cur = (Cursos) cmbCurso.getSelectedItem();
            Estudiante est = (Estudiante) cmbEstudiante.getSelectedItem();
            AnioLectivo anio = (AnioLectivo) cmbAnioLectivo.getSelectedItem();
            Periodo per = (Periodo) cmbPeriodo.getSelectedItem();

            if (est == null || per == null || anio == null) {
                mostrarError("Seleccione estudiante, año lectivo y periodo para exportar el PDF.");
                return;
            }

            // Validación de seguridad en backend (prevención de IDOR para PADRE y ESTUDIANTE)
            boletinService.validarPermisoDescarga(rolAutenticado, idUsuarioAutenticado, est.getIdEstudiante());

            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Guardar Boletín en PDF");
            chooser.setFileFilter(new FileNameExtensionFilter("Documentos PDF (*.pdf)", "pdf"));
            String nombreSugerido = "Boletin_" + est.getNombre().replace(" ", "_") + "_" + per.getNombrePeriodo() + ".pdf";
            chooser.setSelectedFile(new File(nombreSugerido));

            if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                return;
            }

            File archivo = chooser.getSelectedFile();
            if (!archivo.getName().toLowerCase().endsWith(".pdf")) {
                archivo = new File(archivo.getAbsolutePath() + ".pdf");
            }

            boletinService.exportarBoletinPDF(
                    archivo,
                    est.getIdEstudiante(),
                    est.getNombre() + " " + est.getApellido(),
                    cur != null ? cur.getNombreCurso() : "",
                    anio.getAnio(),
                    per.getNombrePeriodo()
            );

            mostrarMensaje("Boletín exportado exitosamente en:\n" + archivo.getAbsolutePath());
        } catch (Exception ex) {
            mostrarError("No fue posible exportar el PDF: " + ex.getMessage());
        }
    }

    private void cambiarEstado() {
        if (idBoletinSeleccionado <= 0) {
            mostrarError("Seleccione un boletín de la tabla.");
            return;
        }
        try {
            String nuevoEstado = String.valueOf(cmbEstado.getSelectedItem());
            boletinService.actualizarEstadoBoletin(idBoletinSeleccionado, nuevoEstado);
            mostrarMensaje("Estado del boletín actualizado correctamente.");
            limpiarFormulario();
            cargarTabla(txtBuscar.getText().trim());
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void eliminar() {
        if (idBoletinSeleccionado <= 0) {
            mostrarError("Seleccione un boletín de la tabla.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "¿Desea eliminar el boletín seleccionado?",
                "Confirmar operación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            boletinService.eliminarBoletin(idBoletinSeleccionado);
            mostrarMensaje("Boletín eliminado correctamente.");
            limpiarFormulario();
            cargarTabla(txtBuscar.getText().trim());
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void seleccionarFila() {
        int viewRow = tabla.getSelectedRow();
        if (viewRow < 0) return;
        int row = tabla.convertRowIndexToModel(viewRow);

        idBoletinSeleccionado = Integer.parseInt(modeloTabla.getValueAt(row, 0).toString());
        String nombreEst = modeloTabla.getValueAt(row, 1).toString();
        String nombreCur = modeloTabla.getValueAt(row, 2).toString();
        int anio = Integer.parseInt(modeloTabla.getValueAt(row, 3).toString());
        String periodo = modeloTabla.getValueAt(row, 4).toString();
        String estado = modeloTabla.getValueAt(row, 8).toString();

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
        for (int i = 0; i < cmbAnioLectivo.getItemCount(); i++) {
            if (cmbAnioLectivo.getItemAt(i).getAnio() == anio) {
                cmbAnioLectivo.setSelectedIndex(i);
                break;
            }
        }
        for (int i = 0; i < cmbPeriodo.getItemCount(); i++) {
            if (cmbPeriodo.getItemAt(i).getNombrePeriodo().equalsIgnoreCase(periodo)) {
                cmbPeriodo.setSelectedIndex(i);
                break;
            }
        }
        cmbEstado.setSelectedItem(estado);

        btnCambiarEstado.setEnabled(true);
        btnEliminar.setEnabled(true);
    }

    private void limpiarFormulario() {
        idBoletinSeleccionado = -1;
        tabla.clearSelection();
        btnCambiarEstado.setEnabled(false);
        btnEliminar.setEnabled(false);
    }

    private <T> JComboBox<T> crearCombo() {
        JComboBox<T> combo = new JComboBox<>();
        configurarCampo(combo);
        return combo;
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
