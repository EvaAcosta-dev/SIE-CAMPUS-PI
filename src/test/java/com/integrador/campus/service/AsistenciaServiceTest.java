package com.integrador.campus.service;

import com.integrador.campus.model.Asistencia;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Date;
import java.sql.SQLException;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias de validaciones básicas para AsistenciaService.
 */
class AsistenciaServiceTest {

    private final AsistenciaService service = new AsistenciaService();

    @Test
    @DisplayName("Debe rechazar lista vacía o nula en registro masivo")
    void testRegistrarAsistenciaMasivaVacia() {
        assertThrows(IllegalArgumentException.class, () -> service.registrarAsistenciaMasiva(null));
        assertThrows(IllegalArgumentException.class, () -> service.registrarAsistenciaMasiva(Collections.emptyList()));
    }

    @Test
    @DisplayName("Debe rechazar registro con campos obligatorios faltantes o estado inválido")
    void testValidarAsistenciaIndividual() {
        assertThrows(IllegalArgumentException.class, () -> service.registrarAsistencia(null));

        Asistencia a = new Asistencia();
        a.setIdEstudiante(1);
        a.setIdMateria(1);
        a.setIdCurso(1);
        a.setFechaClase(new Date(System.currentTimeMillis()));
        a.setEstado("DESCONOCIDO"); // Solo permite PRESENTE, AUSENTE, JUSTIFICADA
        assertThrows(IllegalArgumentException.class, () -> service.registrarAsistencia(a));
    }

    @Test
    @DisplayName("Debe retornar lista vacía en cascada o consulta cuando los filtros son inválidos")
    void testConsultasConIdsInvalidos() throws SQLException {
        assertTrue(service.listarEstudiantesPorCurso(0).isEmpty());
        assertTrue(service.consultarPlanilla(0, 1, new Date(System.currentTimeMillis()), "Todos", "").isEmpty());
    }
}
