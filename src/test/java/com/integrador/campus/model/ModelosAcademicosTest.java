package com.integrador.campus.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Date;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para los modelos (POJOs) de los módulos académicos.
 */
class ModelosAcademicosTest {

    @Test
    @DisplayName("Modelo Matricula: getters, setters y campos auxiliares")
    void testMatriculaModel() {
        Matricula m = new Matricula();
        m.setIdMatricula(10);
        m.setIdEstudiante(5);
        m.setIdCurso(2);
        m.setEstado("ACTIVO");
        m.setObservacion("Sin novedad");
        m.setNombreEstudiante("Ana Gómez");
        m.setNombreCurso("601");

        assertEquals(10, m.getIdMatricula());
        assertEquals(5, m.getIdEstudiante());
        assertEquals(2, m.getIdCurso());
        assertEquals("ACTIVO", m.getEstado());
        assertEquals("Ana Gómez", m.getNombreEstudiante());
        assertEquals("601", m.getNombreCurso());
    }

    @Test
    @DisplayName("Modelo Calificacion y Boletin: getters, setters y campos auxiliares")
    void testCalificacionYBoletinModel() {
        Calificacion c = new Calificacion();
        c.setIdCalificacion(1);
        c.setNota(4.5);
        c.setPeriodo("Periodo 1");
        c.setAnioLectivo(2026);
        c.setNombreMateria("Matemáticas");

        assertEquals(1, c.getIdCalificacion());
        assertEquals(4.5, c.getNota());
        assertEquals("Periodo 1", c.getPeriodo());
        assertEquals(2026, c.getAnioLectivo());
        assertEquals("Matemáticas", c.getNombreMateria());

        Boletin b = new Boletin();
        b.setIdBoletin(3);
        b.setPromedioGeneral(4.2);
        b.setAprobadas(5);
        b.setReprobadas(0);
        b.setEstadoBoletin("GENERADO");

        assertEquals(3, b.getIdBoletin());
        assertEquals(4.2, b.getPromedioGeneral());
        assertEquals(5, b.getAprobadas());
        assertEquals(0, b.getReprobadas());
        assertEquals("GENERADO", b.getEstadoBoletin());
    }

    @Test
    @DisplayName("Modelos Asistencia, Convivencia, AsignacionDocente y Periodo")
    void testAsistenciaConvivenciaAsignacionPeriodo() {
        Asistencia a = new Asistencia();
        a.setIdAsistencia(7);
        a.setEstado("PRESENTE");
        a.setFechaClase(Date.valueOf(LocalDate.of(2026, 5, 10)));
        assertEquals(7, a.getIdAsistencia());
        assertEquals("PRESENTE", a.getEstado());

        Convivencia conv = new Convivencia();
        conv.setIdConvivencia(9);
        conv.setTipoFalta("LEVE");
        conv.setEstado("PENDIENTE");
        assertEquals(9, conv.getIdConvivencia());
        assertEquals("LEVE", conv.getTipoFalta());

        AsignacionDocente asig = new AsignacionDocente();
        asig.setIdAsignacion(4);
        asig.setAnioLectivo(2026);
        asig.setEstado("ACTIVA");
        assertEquals(4, asig.getIdAsignacion());
        assertEquals("ACTIVA", asig.getEstado());

        Periodo p = new Periodo(1, "Periodo 1", 1,
                LocalDate.of(2026, 1, 15), LocalDate.of(2026, 4, 15), true);
        assertEquals("Periodo 1", p.toString());
        assertTrue(p.isActivo());
    }
}
