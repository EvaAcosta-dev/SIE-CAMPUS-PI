package com.integrador.campus.service;

import com.integrador.campus.model.Matricula;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias de validaciones básicas para MatriculaService.
 */
class MatriculaServiceTest {

    private final MatriculaService service = new MatriculaService();

    @Test
    @DisplayName("Debe rechazar matrícula nula")
    void testRegistrarMatriculaNula() {
        Exception ex = assertThrows(IllegalArgumentException.class, () -> service.registrarMatricula(null));
        assertTrue(ex.getMessage().contains("obligatorios"));
    }

    @Test
    @DisplayName("Debe rechazar matrícula sin estudiante válido")
    void testRegistrarMatriculaSinEstudiante() {
        Matricula m = new Matricula();
        m.setIdEstudiante(0);
        m.setIdCurso(1);
        Exception ex = assertThrows(IllegalArgumentException.class, () -> service.registrarMatricula(m));
        assertTrue(ex.getMessage().contains("estudiante"));
    }

    @Test
    @DisplayName("Debe rechazar matrícula sin curso válido")
    void testRegistrarMatriculaSinCurso() {
        Matricula m = new Matricula();
        m.setIdEstudiante(1);
        m.setIdCurso(0);
        Exception ex = assertThrows(IllegalArgumentException.class, () -> service.registrarMatricula(m));
        assertTrue(ex.getMessage().contains("curso"));
    }

    @Test
    @DisplayName("Debe rechazar actualización o eliminación con ID inválido")
    void testActualizarYEliminarIdInvalido() {
        Matricula m = new Matricula();
        m.setIdMatricula(0);
        assertThrows(IllegalArgumentException.class, () -> service.actualizarMatricula(m));
        assertThrows(IllegalArgumentException.class, () -> service.eliminarMatricula(0));
    }

    @Test
    @DisplayName("Debe rechazar registro SP con campos vacíos o fecha de nacimiento futura")
    void testRegistrarEstudianteYMatriculaSPValidaciones() {
        assertThrows(IllegalArgumentException.class, () ->
                service.registrarEstudianteYMatriculaSP("", "Apellido", "a@b.com", "1234",
                        "123", LocalDate.of(2010, 1, 1), "300", 1, 2026));

        assertThrows(IllegalArgumentException.class, () ->
                service.registrarEstudianteYMatriculaSP("Juan", "Pérez", "a@b.com", "1234",
                        "123", LocalDate.now().plusDays(1), "300", 1, 2026));
    }
}
