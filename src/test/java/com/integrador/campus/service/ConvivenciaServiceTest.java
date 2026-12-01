package com.integrador.campus.service;

import com.integrador.campus.model.Convivencia;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Date;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias de validaciones básicas para ConvivenciaService.
 */
class ConvivenciaServiceTest {

    private final ConvivenciaService service = new ConvivenciaService();

    @Test
    @DisplayName("Debe rechazar reporte nulo o sin campos obligatorios")
    void testValidarCamposObligatorios() {
        assertThrows(IllegalArgumentException.class, () -> service.registrarConvivencia(null));

        Convivencia c = new Convivencia();
        c.setIdEstudiante(1);
        c.setIdDocente(1);
        c.setFechaReporte(new Date(System.currentTimeMillis()));
        c.setTipoFalta("LEVE");
        c.setObservacion(""); // Observación vacía
        assertThrows(IllegalArgumentException.class, () -> service.registrarConvivencia(c));
    }

    @Test
    @DisplayName("Debe rechazar actualización o eliminación con ID inválido")
    void testActualizarYEliminarIdInvalido() {
        Convivencia c = new Convivencia();
        c.setIdConvivencia(0);
        assertThrows(IllegalArgumentException.class, () -> service.actualizarConvivencia(c));
        assertThrows(IllegalArgumentException.class, () -> service.eliminarConvivencia(-1));
    }

    @Test
    @DisplayName("Cascada Curso -> Estudiantes debe retornar lista vacía si idCurso <= 0")
    void testCascadaCursoInvalido() throws SQLException {
        assertTrue(service.listarEstudiantesPorCurso(0).isEmpty());
    }
}
