package com.integrador.campus.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias individuales para el modelo AsignacionDocente. */
class AsignacionDocenteTest {
    @Test
    @DisplayName("Getters y setters de AsignacionDocente")
    void testAsignacionDocente() {
        AsignacionDocente a = new AsignacionDocente();
        a.setIdAsignacion(5);
        a.setIdDocente(2);
        a.setIdMateria(3);
        a.setIdCurso(4);
        a.setAnioLectivo(2026);
        a.setEstado("ACTIVA");
        assertEquals(5, a.getIdAsignacion());
        assertEquals(2026, a.getAnioLectivo());
        assertEquals("ACTIVA", a.getEstado());
    }
}
