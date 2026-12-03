package com.integrador.campus.service;

import com.integrador.campus.model.AsignacionDocente;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias de validaciones básicas para AsignacionDocenteService.
 */
class AsignacionDocenteServiceTest {

    private final AsignacionDocenteService service = new AsignacionDocenteService();

    @Test
    @DisplayName("Debe rechazar asignación nula")
    void testRegistrarAsignacionNula() {
        assertThrows(IllegalArgumentException.class, () -> service.registrarAsignacion(null));
    }

    @Test
    @DisplayName("Debe exigir docente, materia, curso y año lectivo válidos")
    void testValidarCamposObligatorios() {
        AsignacionDocente sinDocente = new AsignacionDocente();
        sinDocente.setIdDocente(0);
        assertThrows(IllegalArgumentException.class, () -> service.registrarAsignacion(sinDocente));

        AsignacionDocente sinMateria = new AsignacionDocente();
        sinMateria.setIdDocente(1);
        sinMateria.setIdMateria(0);
        assertThrows(IllegalArgumentException.class, () -> service.registrarAsignacion(sinMateria));

        AsignacionDocente sinCurso = new AsignacionDocente();
        sinCurso.setIdDocente(1);
        sinCurso.setIdMateria(1);
        sinCurso.setIdCurso(0);
        assertThrows(IllegalArgumentException.class, () -> service.registrarAsignacion(sinCurso));

        AsignacionDocente sinAnio = new AsignacionDocente();
        sinAnio.setIdDocente(1);
        sinAnio.setIdMateria(1);
        sinAnio.setIdCurso(1);
        sinAnio.setAnioLectivo(0);
        assertThrows(IllegalArgumentException.class, () -> service.registrarAsignacion(sinAnio));
    }

    @Test
    @DisplayName("Debe rechazar actualización o eliminación con ID inválido")
    void testActualizarYEliminarIdInvalido() {
        AsignacionDocente a = new AsignacionDocente();
        a.setIdAsignacion(0);
        assertThrows(IllegalArgumentException.class, () -> service.actualizarAsignacion(a));
        assertThrows(IllegalArgumentException.class, () -> service.eliminarAsignacion(-1));
    }
}
