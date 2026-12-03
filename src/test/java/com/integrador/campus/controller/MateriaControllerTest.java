package com.integrador.campus.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.event.ActionEvent;
import java.awt.HeadlessException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.integrador.campus.dao.MateriaDao;
import com.integrador.campus.model.Materia;
import com.integrador.campus.view.Modulo.MateriaFormPanel;

/**
 * Pruebas de {@link MateriaController} sin Mockito (incompatible con JDK 25).
 * Usa stubs reales y modo headless de AWT.
 */
class MateriaControllerTest {

    static {
        System.setProperty("java.awt.headless", "true");
    }

    private static class MateriaDaoStub extends MateriaDao {
        private final List<Materia> materias = new ArrayList<>();
        int llamadasRegistrar = 0;
        int llamadasEliminar = 0;
        String ultimoTextoBusqueda;
        boolean ultimoRegistroExitoso = false;

        @Override
        public boolean registrarMateria(Materia materia) {
            llamadasRegistrar++;
            materias.add(materia);
            ultimoRegistroExitoso = true;
            return true;
        }

        @Override
        public List<Materia> listaMaterias(String value) throws SQLException {
            ultimoTextoBusqueda = value;
            List<Materia> resultado = new ArrayList<>();
            for (Materia m : materias) {
                if (m.getNombreMateria().toLowerCase().contains(value.toLowerCase())) {
                    resultado.add(m);
                }
            }
            return resultado;
        }

        @Override
        public boolean actualizarMateria(Materia materia) {
            for (int i = 0; i < materias.size(); i++) {
                if (materias.get(i).getIdMateria() == materia.getIdMateria()) {
                    materias.set(i, materia);
                    return true;
                }
            }
            return false;
        }

        @Override
        public boolean eliminarMateria(int idMateria) {
            llamadasEliminar++;
            return materias.removeIf(m -> m.getIdMateria() == idMateria);
        }
    }

    private static class MateriaFormPanelStub extends MateriaFormPanel {
        String nombreCurso;
        String textoBusqueda;
        boolean confirmarResultado = true;
        int llamadasMostrarError = 0;
        int llamadasLimpiarFormulario = 0;
        int llamadasLlenarTabla = 0;
        List<Materia> ultimaListaLlenarTabla;

        MateriaFormPanelStub() {
            super();
        }

        @Override
        public String getNombreCurso() {
            return nombreCurso == null ? "" : nombreCurso;
        }

        @Override
        public String getTextoBusqueda() {
            return textoBusqueda == null ? "" : textoBusqueda;
        }

        @Override
        public boolean confirmar(String mensaje) {
            return confirmarResultado;
        }

        @Override
        public void mostrarError(String mensaje) {
            llamadasMostrarError++;
        }

        @Override
        public void limpiarFormulario() {
            llamadasLimpiarFormulario++;
            super.limpiarFormulario();
        }

        @Override
        public void llenarTablaCursos(List<Materia> materias) {
            llamadasLlenarTabla++;
            ultimaListaLlenarTabla = new ArrayList<>(materias);
            super.llenarTablaCursos(materias);
        }
    }

    private MateriaFormPanelStub vista;
    private MateriaDaoStub dao;
    private MateriaController controller;

    @BeforeEach
    void setUp() throws SQLException {
        vista = new MateriaFormPanelStub();
        dao = new MateriaDaoStub();
        whenNombreCurso("Matemáticas");
        whenTextoBusqueda("");
        dao.listaMaterias("");
        controller = new MateriaController(vista, new Materia(), dao);
    }

    private void whenNombreCurso(String nombre) {
        vista.nombreCurso = nombre;
    }

    private void whenTextoBusqueda(String texto) {
        vista.textoBusqueda = texto;
    }

    private void cuandoPresionaBoton(javax.swing.JButton boton, String comando) {
        controller.actionPerformed(new ActionEvent(boton, ActionEvent.ACTION_PERFORMED, comando));
    }

    @Test
    @DisplayName("Guardar materia valida campos y delega al DAO cuando todo es correcto")
    void guardarMateriaExitoso() throws SQLException {
        whenNombreCurso("Matemáticas");

        try {
            cuandoPresionaBoton(vista.getBtnGuardarCurso(), "guardar");
        } catch (HeadlessException ignored) {
            // JOptionPane no funciona en modo headless
        }

        assertEquals(1, dao.llamadasRegistrar, "El DAO debe recibir la llamada de registrar");
        assertTrue(dao.ultimoRegistroExitoso);
    }

    @Test
    @DisplayName("Guardar con nombre vacía muestra error y no llama al DAO")
    void guardarNombreVacioNoLlamaDao() throws SQLException {
        whenNombreCurso("");

        cuandoPresionaBoton(vista.getBtnGuardarCurso(), "guardar");

        assertEquals(0, dao.llamadasRegistrar, "El DAO no debe llamarse con nombre vacío");
        assertEquals(1, vista.llamadasMostrarError, "Se debe mostrar error de validación");
    }

    @Test
    @DisplayName("Buscar delega al DAO y llena la tabla con resultados")
    void buscarMateriaLlenaTabla() throws SQLException {
        dao.materias.add(new Materia(1, "Matemáticas"));
        whenTextoBusqueda("Mat");

        cuandoPresionaBoton(vista.getBtnBuscarCurso(), "buscar");

        assertEquals("Mat", dao.ultimoTextoBusqueda, "El DAO debe recibir el texto de búsqueda");
        assertEquals(1, vista.ultimaListaLlenarTabla.size(), "La tabla debe recibir 1 materia");
    }

    @Test
    @DisplayName("Eliminar obtiene id de la tabla y llama al DAO cuando se confirma")
    void eliminarMateriaLlamaDao() throws SQLException {
        dao.materias.add(new Materia(1, "Matemáticas"));
        vista.confirmarResultado = true;

        JTable tabla = vista.getTabla();
        DefaultTableModel modelo = vista.getModeloTabla();
        modelo.setRowCount(0);
        modelo.addRow(new Object[]{1, "Matemáticas"});
        tabla.getSelectionModel().setSelectionInterval(0, 0);

        try {
            cuandoPresionaBoton(vista.getBtnEliminarCurso(), "eliminar");
        } catch (HeadlessException ignored) {
            // JOptionPane no funciona en modo headless
        }

        assertEquals(1, dao.llamadasEliminar, "El DAO debe recibir la llamada de eliminar");
    }
}
