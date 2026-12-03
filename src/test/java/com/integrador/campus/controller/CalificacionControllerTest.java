package com.integrador.campus.controller;

import com.integrador.campus.model.Calificacion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias individuales para CalificacionController. */
class CalificacionControllerTest {
    private final CalificacionController ctrl = new CalificacionController();

    @Test
    @DisplayName("1. Rechaza calificación nula")
    void testRegistrarNula() {
        assertFalse(ctrl.registrarCalificacion(null));
    }

    @Test
    @DisplayName("2. Rechaza nota mayor a 5.0")
    void testNotaMayorACinco() {
        Calificacion cal = new Calificacion();
        cal.setNota(5.5);
        assertFalse(ctrl.registrarCalificacion(cal));
    }

    @Test
    @DisplayName("3. Rechaza nota menor a 0.0")
    void testNotaMenorACero() {
        Calificacion cal = new Calificacion();
        cal.setNota(-1.0);
        assertFalse(ctrl.registrarCalificacion(cal));
    }

    @Test
    @DisplayName("4. Rechaza actualización y eliminación con ID inválido")
    void testActualizarYEliminarInvalido() {
        assertFalse(ctrl.actualizarCalificacion(new Calificacion()));
        assertFalse(ctrl.eliminarCalificacion(0));
    }
}
