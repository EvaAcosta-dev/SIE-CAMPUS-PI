package com.integrador.campus.service;

import com.integrador.campus.model.Calificacion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias de validaciones básicas para NotaService.
 */
class NotaServiceTest {

    private final NotaService service = new NotaService();

    @Test
    @DisplayName("Debe rechazar calificación nula o sin llaves requeridas")
    void testValidarCamposObligatorios() {
        assertThrows(IllegalArgumentException.class, () -> service.registrarCalificacion(null));

        Calificacion c = new Calificacion();
        c.setIdCurso(0);
        assertThrows(IllegalArgumentException.class, () -> service.registrarCalificacion(c));

        c.setIdCurso(1);
        c.setIdEstudiante(1);
        c.setIdMateria(1);
        c.setPeriodo("");
        c.setAnioLectivo(2026);
        c.setNota(4.0);
        assertThrows(IllegalArgumentException.class, () -> service.registrarCalificacion(c));
    }

    @Test
    @DisplayName("Debe rechazar notas fuera del rango permitido (0.0 a 5.0)")
    void testValidarRangoNota() {
        Calificacion c = new Calificacion();
        c.setIdCurso(1);
        c.setIdEstudiante(1);
        c.setIdMateria(1);
        c.setPeriodo("Periodo 1");
        c.setAnioLectivo(2026);

        c.setNota(-0.1);
        assertThrows(IllegalArgumentException.class, () -> service.registrarCalificacion(c));

        c.setNota(5.1);
        assertThrows(IllegalArgumentException.class, () -> service.registrarCalificacion(c));
    }

    @Test
    @DisplayName("Debe rechazar actualización o eliminación con ID inválido")
    void testActualizarYEliminarIdInvalido() {
        Calificacion c = new Calificacion();
        c.setIdCalificacion(0);
        c.setNota(4.0);
        assertThrows(IllegalArgumentException.class, () -> service.actualizarCalificacion(c));
        assertThrows(IllegalArgumentException.class, () -> service.eliminarCalificacion(0));
    }

    @Test
    @DisplayName("Cascada Curso -> Estudiantes debe retornar lista vacía si idCurso <= 0")
    void testCascadaCursoInvalido() throws SQLException {
        assertTrue(service.listarEstudiantesPorCurso(0).isEmpty());
    }
}
