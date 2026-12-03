package com.integrador.campus.controller;

import com.integrador.campus.model.Boletin;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias individuales para BoletinController. */
class BoletinControllerTest {
    private final BoletinController ctrl = new BoletinController();

    @Test
    @DisplayName("1. Rechaza actualización de estado con ID inválido")
    void testActualizarEstadoIdInvalido() {
        assertFalse(ctrl.actualizarEstadoBoletin(0, "PUBLICADO"));
    }

    @Test
    @DisplayName("2. Rechaza actualización de estado vacío")
    void testActualizarEstadoVacio() {
        assertFalse(ctrl.actualizarEstadoBoletin(1, ""));
    }

    @Test
    @DisplayName("3. Rechaza eliminación con ID inválido")
    void testEliminarIdInvalido() {
        assertFalse(ctrl.eliminarBoletin(0));
    }

    @Test
    @DisplayName("4. Rechaza generación SP con boletín vacío")
    void testGenerarSPInvalido() {
        assertFalse(ctrl.generarBoletinSP(1, 1, new Boletin()));
    }
}
