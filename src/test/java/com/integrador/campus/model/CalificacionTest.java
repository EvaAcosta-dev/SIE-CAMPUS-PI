package com.integrador.campus.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias individuales para el modelo Calificacion. */
class CalificacionTest {
    @Test
    @DisplayName("Getters y setters de Calificacion")
    void testCalificacion() {
        Calificacion c = new Calificacion();
        c.setIdCalificacion(12);
        c.setIdEstudiante(4);
        c.setIdMateria(3);
        c.setIdCurso(2);
        c.setNota(4.8);
        c.setPeriodo("Periodo 1");
        c.setAnioLectivo(2026);
        assertEquals(12, c.getIdCalificacion());
        assertEquals(4.8, c.getNota());
        assertEquals("Periodo 1", c.getPeriodo());
    }
}
