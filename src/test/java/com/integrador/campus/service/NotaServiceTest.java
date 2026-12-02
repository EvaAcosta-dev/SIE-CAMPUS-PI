package com.integrador.campus.service;

import com.integrador.campus.dao.AnioLectivoDao;
import com.integrador.campus.dao.CalificacionDao;
import com.integrador.campus.dao.CursoDao;
import com.integrador.campus.dao.EstudianteDao;
import com.integrador.campus.dao.MateriaDao;
import com.integrador.campus.dao.PeriodoDao;
import com.integrador.campus.model.AnioLectivo;
import com.integrador.campus.model.Calificacion;
import com.integrador.campus.model.Periodo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias de validaciones básicas para NotaService.
 */
class NotaServiceTest {

    private final NotaService service = new NotaService();

    @Test
    @DisplayName("Debe rechazar calificación nula o sin llaves requeridas")
    void testValidarCamposObligatorios() {
        assertThrows(IllegalArgumentException.class, () -> service.registrarCalificacion(null));

        Calificacion c = new Calificacion();
        c.setIdCurso(0);
        assertThrows(IllegalArgumentException.class, () -> service.registrarCalificacion(c));

        c.setIdCurso(1);
        c.setIdEstudiante(1);
        c.setIdMateria(1);
        c.setPeriodo("");
        c.setAnioLectivo(2026);
        c.setNota(4.0);
        assertThrows(IllegalArgumentException.class, () -> service.registrarCalificacion(c));
    }

    @Test
    @DisplayName("Debe rechazar notas fuera del rango permitido (0.0 a 5.0)")
    void testValidarRangoNota() {
        Calificacion c = new Calificacion();
        c.setIdCurso(1);
        c.setIdEstudiante(1);
        c.setIdMateria(1);
        c.setPeriodo("Periodo 1");
        c.setAnioLectivo(2026);

        c.setNota(-0.1);
        assertThrows(IllegalArgumentException.class, () -> service.registrarCalificacion(c));

        c.setNota(5.1);
        assertThrows(IllegalArgumentException.class, () -> service.registrarCalificacion(c));
    }

    @Test
    @DisplayName("Debe rechazar actualización o eliminación con ID inválido")
    void testActualizarYEliminarIdInvalido() {
        Calificacion c = new Calificacion();
        c.setIdCalificacion(0);
        c.setNota(4.0);
        assertThrows(IllegalArgumentException.class, () -> service.actualizarCalificacion(c));
        assertThrows(IllegalArgumentException.class, () -> service.eliminarCalificacion(0));
    }

    @Test
    @DisplayName("Cascada Curso -> Estudiantes debe retornar lista vacía si idCurso <= 0")
    void testCascadaCursoInvalido() throws SQLException {
        assertTrue(service.listarEstudiantesPorCurso(0).isEmpty());
    }

    @Test
    @DisplayName("Triple Validación: bloquea si año inactivo, periodo deshabilitado o fecha fuera de rango")
    void testTripleValidacionBloqueosYExito() throws SQLException {
        final String[] estadoAnio = {"INACTIVO"};
        final boolean[] periodoActivo = {false};
        final LocalDate[] rangoPeriodo = {LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 30)};

        AnioLectivoDao anioDaoStub = new AnioLectivoDao() {
            @Override
            public List<AnioLectivo> listaAnioLectivos(String value) {
                AnioLectivo a = new AnioLectivo();
                a.setAnio(2026);
                a.setEstado(estadoAnio[0]);
                return List.of(a);
            }
        };

        PeriodoDao periodoDaoStub = new PeriodoDao() {
            @Override
            public List<Periodo> listarPeriodos() {
                Periodo p = new Periodo(1, "Periodo 1", 1, rangoPeriodo[0], rangoPeriodo[1], periodoActivo[0]);
                p.setAnio(2026);
                return List.of(p);
            }
        };

        NotaService notaSrv = new NotaService(
                new CalificacionDao(), new CursoDao(), new EstudianteDao(),
                new MateriaDao(), periodoDaoStub, anioDaoStub);

        LocalDate hoy = LocalDate.of(2026, 5, 15);

        // 1. Año INACTIVO -> bloqueado
        assertThrows(IllegalArgumentException.class, () ->
                notaSrv.validarVentanaCargaNotas(2026, "Periodo 1", hoy));

        // 2. Año ACTIVO pero Periodo DESHABILITADO -> bloqueado
        estadoAnio[0] = "ACTIVO";
        assertThrows(IllegalArgumentException.class, () ->
                notaSrv.validarVentanaCargaNotas(2026, "Periodo 1", hoy));

        // 3. Año ACTIVO, Periodo HABILITADO pero fecha FUERA DE RANGO -> bloqueado
        periodoActivo[0] = true;
        rangoPeriodo[0] = LocalDate.of(2026, 4, 1);
        rangoPeriodo[1] = LocalDate.of(2026, 4, 30);
        assertThrows(IllegalArgumentException.class, () ->
                notaSrv.validarVentanaCargaNotas(2026, "Periodo 1", hoy));

        // 4. Las 3 condiciones cumplidas simultáneamente -> permitido
        rangoPeriodo[0] = LocalDate.of(2026, 5, 1);
        rangoPeriodo[1] = LocalDate.of(2026, 5, 30);
        assertDoesNotThrow(() -> notaSrv.validarVentanaCargaNotas(2026, "Periodo 1", hoy));
    }
}
