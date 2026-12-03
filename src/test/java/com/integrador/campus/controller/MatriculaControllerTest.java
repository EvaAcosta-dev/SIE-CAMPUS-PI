package com.integrador.campus.controller;

import com.integrador.campus.model.Matricula;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias individuales para MatriculaController. */
class MatriculaControllerTest {
    private final MatriculaController ctrl = new MatriculaController();

    @Test
    @DisplayName("1. Rechaza matrícula nula")
    void testRegistrarNula() {
        assertFalse(ctrl.registrarMatricula(null));
    }

    @Test
    @DisplayName("2. Rechaza matrícula sin estudiante ni curso")
    void testRegistrarSinIds() {
        assertFalse(ctrl.registrarMatricula(new Matricula()));
    }

    @Test
    @DisplayName("3. Rechaza actualización con ID inválido")
    void testActualizarInvalido() {
        assertFalse(ctrl.actualizarMatricula(new Matricula()));
    }

    @Test
    @DisplayName("4. Rechaza eliminación con ID inválido")
    void testEliminarInvalido() {
        assertFalse(ctrl.eliminarMatricula(0));
    }

    @Test
    @DisplayName("5. Rechaza registro SP con fecha de nacimiento futura")
    void testRegistrarSPFechaFutura() {
        assertFalse(ctrl.registrarMatriculaEstudianteSP(
                "Ana", "López", "ana@campus.com", "1234", "1001",
                LocalDate.now().plusDays(1), "300", 1, 2026));
    }
}
