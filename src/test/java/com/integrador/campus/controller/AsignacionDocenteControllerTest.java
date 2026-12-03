package com.integrador.campus.controller;

import com.integrador.campus.model.AsignacionDocente;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias individuales para AsignacionDocenteController. */
class AsignacionDocenteControllerTest {
    private final AsignacionDocenteController ctrl = new AsignacionDocenteController();

    @Test
    @DisplayName("1. Rechaza asignación nula")
    void testRegistrarNula() {
        assertFalse(ctrl.registrarAsignacion(null));
    }

    @Test
    @DisplayName("2. Rechaza asignación sin docente/materia/curso")
    void testRegistrarVacia() {
        assertFalse(ctrl.registrarAsignacion(new AsignacionDocente()));
    }

    @Test
    @DisplayName("3. Rechaza actualización con ID inválido")
    void testActualizarInvalida() {
        assertFalse(ctrl.actualizarAsignacion(new AsignacionDocente()));
    }

    @Test
    @DisplayName("4. Rechaza eliminación con ID inválido")
    void testEliminarInvalida() {
        assertFalse(ctrl.eliminarAsignacion(0));
    }
}
