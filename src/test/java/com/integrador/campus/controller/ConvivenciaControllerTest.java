package com.integrador.campus.controller;

import com.integrador.campus.model.Convivencia;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias individuales para ConvivenciaController. */
class ConvivenciaControllerTest {
    private final ConvivenciaController ctrl = new ConvivenciaController();

    @Test
    @DisplayName("1. Rechaza reporte nulo")
    void testRegistrarNulo() {
        assertFalse(ctrl.registrarConvivencia(null));
    }

    @Test
    @DisplayName("2. Rechaza reporte vacío")
    void testRegistrarVacio() {
        assertFalse(ctrl.registrarConvivencia(new Convivencia()));
    }

    @Test
    @DisplayName("3. Rechaza actualización con ID inválido")
    void testActualizarInvalido() {
        assertFalse(ctrl.actualizarConvivencia(new Convivencia()));
    }

    @Test
    @DisplayName("4. Rechaza eliminación con ID inválido")
    void testEliminarInvalido() {
        assertFalse(ctrl.eliminarConvivencia(0));
    }
}
