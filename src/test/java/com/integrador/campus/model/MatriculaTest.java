package com.integrador.campus.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias individuales para el modelo Matricula. */
class MatriculaTest {
    @Test
    @DisplayName("Getters y setters de Matricula")
    void testMatricula() {
        Matricula m = new Matricula();
        m.setIdMatricula(9);
        m.setIdEstudiante(11);
        m.setIdCurso(3);
        m.setEstado("ACTIVO");
        assertEquals(9, m.getIdMatricula());
        assertEquals(11, m.getIdEstudiante());
        assertEquals("ACTIVO", m.getEstado());
    }
}
