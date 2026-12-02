package com.integrador.campus.controller;

import com.integrador.campus.model.Asistencia;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.sql.Date;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias individuales para AsistenciaController. */
class AsistenciaControllerTest {
    private final AsistenciaController ctrl = new AsistenciaController();

    @Test
    @DisplayName("1. Rechaza asistencia nula")
    void testRegistrarNula() {
        assertFalse(ctrl.registrarAsistencia(null));
    }

    @Test
    @DisplayName("2. Rechaza asistencia sin estudiante/materia/curso")
    void testRegistrarVacia() {
        assertFalse(ctrl.registrarAsistencia(new Asistencia()));
    }

    @Test
    @DisplayName("3. Rechaza estado de asistencia inválido")
    void testEstadoInvalido() {
        Asistencia a = new Asistencia();
        a.setIdEstudiante(1);
        a.setIdMateria(1);
        a.setIdCurso(1);
        a.setFechaClase(Date.valueOf(LocalDate.now()));
        a.setEstado("OTRO");
        assertFalse(ctrl.registrarAsistencia(a));
    }

    @Test
    @DisplayName("4. Rechaza asistencia sin fecha de clase")
    void testSinFecha() {
        Asistencia a = new Asistencia();
        a.setIdEstudiante(1);
        a.setIdMateria(1);
        a.setIdCurso(1);
        a.setEstado("PRESENTE");
        assertFalse(ctrl.registrarAsistencia(a));
    }
}
