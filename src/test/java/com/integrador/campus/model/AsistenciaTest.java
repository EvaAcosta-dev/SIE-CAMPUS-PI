package com.integrador.campus.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.sql.Date;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias individuales para el modelo Asistencia. */
class AsistenciaTest {
    @Test
    @DisplayName("Getters y setters de Asistencia")
    void testAsistencia() {
        Asistencia a = new Asistencia();
        a.setIdAsistencia(1);
        a.setIdEstudiante(10);
        a.setIdMateria(2);
        a.setIdCurso(3);
        a.setEstado("PRESENTE");
        a.setFechaClase(Date.valueOf(LocalDate.of(2026, 5, 10)));
        a.setObservacion("A tiempo");
        assertEquals(1, a.getIdAsistencia());
        assertEquals(10, a.getIdEstudiante());
        assertEquals("PRESENTE", a.getEstado());
        assertEquals("A tiempo", a.getObservacion());
    }
}
