package com.integrador.campus.view.Modulo;

import com.formdev.flatlaf.FlatClientProperties;
import com.integrador.campus.model.AnioLectivo;
import com.integrador.campus.model.AsignacionDocente;
import com.integrador.campus.model.Cursos;
import com.integrador.campus.model.Docente;
import com.integrador.campus.model.Materia;
import com.integrador.campus.service.AsignacionDocenteService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;

/**
 * Vista del módulo de Asignación Docente.
 * Reemplaza todos los campos de ID por JComboBox dinámicos cargados desde AsignacionDocenteService,
 * manteniendo el diseño de dos columnas estándar del proyecto.
 */
public class AsignacionDocentePanel extends JPanel {

    private final Color azulOscuro = new Color(25, 45, 80);
    private final Color fondo = new Color(245, 247, 251);

    private final AsignacionDocenteService asignacionService = new AsignacionDocenteService();

    // Componentes del formulario
    private final JComboBox<Docente> cmbDocente;
    private final JComboBox<Materia> cmbMateria;
    private final JComboBox<Cursos> cmbCurso;
    private final JComboBox<AnioLectivo> cmbAnioLectivo;
    private final JComboBox<String> cmbEstado;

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

    private int idAsignacionSeleccionada = -1;

    /**
     * Constructor principal: construye el formulario izquierdo y la tabla derecha,
     * enlaza eventos y carga los selectores dinámicos desde la base de datos.
     */
    public AsignacionDocentePanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(fondo);
        setBorder(new EmptyBorder(15, 15, 15, 15));

        // ==================== PANEL IZQUIERDO: FORMULARIO ====================
        JPanel panelFormulario = new JPanel();
        panelFormulario.setLayout(new BoxLayout(panelFormulario, BoxLayout.Y_AXIS));
        panelFormulario.setBackground(Color.WHITE);
        panelFormulario.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel lblTitulo = new JLabel("Asignación Docente");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setForeground(azulOscuro);
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDescripcion = new JLabel("Asigna materias y cursos a los docentes.");
        lblDescripcion.setForeground(new Color(110, 120, 135));
        lblDescripcion.setAlignmentX(Component.LEFT_ALIGNMENT);

        cmbDocente = crearCombo();
        cmbMateria = crearCombo();
        cmbCurso = crearCombo();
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

        cmbEstado = new JComboBox<>(new String[]{"ACTIVA", "SUSPENDIDA", "FINALIZADA"});
        configurarCampo(cmbEstado);

        btnGuardar = crearBoton("Guardar asignación");
        btnActualizar = crearBoton("Actualizar");
        btnEliminar = crearBoton("Eliminar");
        btnLimpiar = crearBoton("Limpiar");

        panelFormulario.add(lblTitulo);
        panelFormulario.add(Box.createVerticalStrut(5));
        panelFormulario.add(lblDescripcion);
        panelFormulario.add(Box.createVerticalStrut(18));

        agregarCampo(panelFormulario, "Docente", cmbDocente);
        agregarCampo(panelFormulario, "Materia / Asignatura", cmbMateria);
        agregarCampo(panelFormulario, "Curso", cmbCurso);
        agregarCampo(panelFormulario, "Año lectivo", cmbAnioLectivo);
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

        JLabel lblLista = new JLabel("Cargas académicas registradas");
        lblLista.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblLista.setForeground(azulOscuro);

        JPanel panelBusqueda = new JPanel(new BorderLayout(8, 0));
        panelBusqueda.setBackground(Color.WHITE);
        panelBusqueda.setBorder(new EmptyBorder(12, 12, 12, 12));

        txtBuscar = new JTextField();
        txtBuscar.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT,
                "Buscar por docente, materia, curso o estado...");
        txtBuscar.putClientProperty(FlatClientProperties.STYLE, "showClearButton: true");

        btnBuscar = new JButton("Buscar");
        btnMostrarTodos = new JButton("Mostrar todos");

        JPanel accionesBusqueda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        accionesBusqueda.setOpaque(false);
        accionesBusqueda.add(btnBuscar);
        accionesBusqueda.add(btnMostrarTodos);

        panelBusqueda.add(txtBuscar, BorderLayout.CENTER);
        panelBusqueda.add(accionesBusqueda, BorderLayout.EAST);

        String[] columnas = {"ID", "Docente", "Materia", "Curso", "Año", "Estado"};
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
     * Configura los eventos de botones, campo de búsqueda y selección en tabla.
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
     * Carga dinámicamente docentes, materias, cursos y años lectivos vía Service.
     */
    private void cargarCombos() {
        try {
            cmbDocente.removeAllItems();
            for (Docente d : asignacionService.listarDocentes()) {
                cmbDocente.addItem(d);
            }

            cmbMateria.removeAllItems();
            for (Materia m : asignacionService.listarMaterias()) {
                cmbMateria.addItem(m);
            }

            cmbCurso.removeAllItems();
            for (Cursos c : asignacionService.listarCursos()) {
                cmbCurso.addItem(c);
            }

            cmbAnioLectivo.removeAllItems();
            for (AnioLectivo a : asignacionService.listarAniosLectivos()) {
                cmbAnioLectivo.addItem(a);
            }
        } catch (Exception ex) {
            mostrarError("Error al cargar listas desplegables: " + ex.getMessage());
        }
    }

    /**
     * Carga la tabla de asignaciones docentes aplicando el filtro recibido.
     */
    private void cargarTabla(String filtro) {
        try {
            List<AsignacionDocente> lista = asignacionService.listarAsignaciones(filtro);
            modeloTabla.setRowCount(0);
            for (AsignacionDocente a : lista) {
                modeloTabla.addRow(new Object[]{
                        a.getIdAsignacion(),
                        a.getNombreDocente() != null ? a.getNombreDocente() : "ID " + a.getIdDocente(),
                        a.getNombreMateria() != null ? a.getNombreMateria() : "ID " + a.getIdMateria(),
                        a.getNombreCurso() != null ? a.getNombreCurso() : "ID " + a.getIdCurso(),
                        a.getAnioLectivo(),
                        a.getEstado()
                });
            }
        } catch (Exception ex) {
            mostrarError("Error al listar asignaciones: " + ex.getMessage());
        }
    }

    /**
     * Guarda una nueva asignación docente delegando las validaciones a AsignacionDocenteService.
     */
    private void guardar() {
        try {
            AsignacionDocente a = construirDesdeFormulario();
            asignacionService.registrarAsignacion(a);
            mostrarMensaje("Asignación docente registrada correctamente.");
            limpiarFormulario();
            cargarTabla(txtBuscar.getText().trim());
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    /**
     * Actualiza la asignación seleccionada en la tabla.
     */
    private void actualizar() {
        if (idAsignacionSeleccionada <= 0) {
            mostrarError("Seleccione una asignación de la tabla.");
            return;
        }
        try {
            AsignacionDocente a = construirDesdeFormulario();
            a.setIdAsignacion(idAsignacionSeleccionada);
            asignacionService.actualizarAsignacion(a);
            mostrarMensaje("Asignación actualizada correctamente.");
            limpiarFormulario();
            cargarTabla(txtBuscar.getText().trim());
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    /**
     * Elimina la asignación seleccionada previa confirmación.
     */
    private void eliminar() {
        if (idAsignacionSeleccionada <= 0) {
            mostrarError("Seleccione una asignación de la tabla.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "¿Desea eliminar la asignación seleccionada?",
                "Confirmar operación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            asignacionService.eliminarAsignacion(idAsignacionSeleccionada);
            mostrarMensaje("Asignación eliminada correctamente.");
            limpiarFormulario();
            cargarTabla(txtBuscar.getText().trim());
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
    }

    private AsignacionDocente construirDesdeFormulario() {
        Docente doc = (Docente) cmbDocente.getSelectedItem();
        Materia mat = (Materia) cmbMateria.getSelectedItem();
        Cursos cur = (Cursos) cmbCurso.getSelectedItem();
        AnioLectivo anio = (AnioLectivo) cmbAnioLectivo.getSelectedItem();

        AsignacionDocente a = new AsignacionDocente();
        a.setIdDocente(doc != null ? doc.getIdDocente() : 0);
        a.setIdMateria(mat != null ? mat.getIdMateria() : 0);
        a.setIdCurso(cur != null ? cur.getIdCurso() : 0);
        a.setAnioLectivo(anio != null ? anio.getAnio() : 0);
        a.setEstado(String.valueOf(cmbEstado.getSelectedItem()));
        return a;
    }

    /**
     * Carga en los selectores del formulario la fila seleccionada en la tabla.
     */
    private void seleccionarFila() {
        int viewRow = tabla.getSelectedRow();
        if (viewRow < 0) return;
        int row = tabla.convertRowIndexToModel(viewRow);

        idAsignacionSeleccionada = Integer.parseInt(modeloTabla.getValueAt(row, 0).toString());
        String nombreDoc = modeloTabla.getValueAt(row, 1).toString();
        String nombreMat = modeloTabla.getValueAt(row, 2).toString();
        String nombreCur = modeloTabla.getValueAt(row, 3).toString();
        int anio = Integer.parseInt(modeloTabla.getValueAt(row, 4).toString());
        String estado = modeloTabla.getValueAt(row, 5).toString();

        for (int i = 0; i < cmbDocente.getItemCount(); i++) {
            Docente d = cmbDocente.getItemAt(i);
            if ((d.getNombre() + " " + d.getApellido()).equalsIgnoreCase(nombreDoc)) {
                cmbDocente.setSelectedIndex(i);
                break;
            }
        }
        for (int i = 0; i < cmbMateria.getItemCount(); i++) {
            if (cmbMateria.getItemAt(i).getNombreMateria().equalsIgnoreCase(nombreMat)) {
                cmbMateria.setSelectedIndex(i);
                break;
            }
        }
        for (int i = 0; i < cmbCurso.getItemCount(); i++) {
            if (cmbCurso.getItemAt(i).getNombreCurso().equalsIgnoreCase(nombreCur)) {
                cmbCurso.setSelectedIndex(i);
                break;
            }
        }
        for (int i = 0; i < cmbAnioLectivo.getItemCount(); i++) {
            if (cmbAnioLectivo.getItemAt(i).getAnio() == anio) {
                cmbAnioLectivo.setSelectedIndex(i);
                break;
            }
        }
        cmbEstado.setSelectedItem(estado);

        btnGuardar.setEnabled(false);
        btnActualizar.setEnabled(true);
        btnEliminar.setEnabled(true);
    }

    private void limpiarFormulario() {
        idAsignacionSeleccionada = -1;
        if (cmbDocente.getItemCount() > 0) cmbDocente.setSelectedIndex(0);
        if (cmbMateria.getItemCount() > 0) cmbMateria.setSelectedIndex(0);
        if (cmbCurso.getItemCount() > 0) cmbCurso.setSelectedIndex(0);
        if (cmbAnioLectivo.getItemCount() > 0) cmbAnioLectivo.setSelectedIndex(0);
        cmbEstado.setSelectedIndex(0);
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
