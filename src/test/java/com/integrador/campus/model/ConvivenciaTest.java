package com.integrador.campus.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias individuales para el modelo Convivencia. */
class ConvivenciaTest {
    @Test
    @DisplayName("Getters y setters de Convivencia")
    void testConvivencia() {
        Convivencia c = new Convivencia();
        c.setIdConvivencia(3);
        c.setIdEstudiante(7);
        c.setIdDocente(2);
        c.setTipoFalta("LEVE");
        c.setEstado("PENDIENTE");
        assertEquals(3, c.getIdConvivencia());
        assertEquals("LEVE", c.getTipoFalta());
        assertEquals("PENDIENTE", c.getEstado());
    }
}
