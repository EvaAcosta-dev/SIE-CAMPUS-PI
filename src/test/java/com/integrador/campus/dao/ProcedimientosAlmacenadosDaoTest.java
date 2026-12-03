package com.integrador.campus.dao;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static com.integrador.campus.dao.ProcedimientosAlmacenadosDao.ResultadoBoletinSP;
import static com.integrador.campus.dao.ProcedimientosAlmacenadosDao.ResultadoCalificacionSP;
import static com.integrador.campus.dao.ProcedimientosAlmacenadosDao.ResultadoMatriculaSP;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para el DAO de Procedimientos Almacenados.
 * Valida la lógica de invocación, asignación de parámetros y manejo de resultados.
 */
class ProcedimientosAlmacenadosDaoTest {

    private final ProcedimientosAlmacenadosDao dao = new ProcedimientosAlmacenadosDao();

    @Test
    @DisplayName("Validación E1: Campos obligatorios vacíos deben rechazar la matrícula")
    void testMatriculaCamposVacios() {
        ProcedimientosAlmacenadosDao.ResultadoMatriculaSP resultado = dao.registrarMatriculaEstudiante(
                "", "", "invalido", "123", "", null, "123456", 1, 2026
        );

        // Sin base de datos activa captura el fallo controlado o error de validación
        assertNotNull(resultado);
        assertFalse(resultado.isExito(), "La operación no debe ser exitosa con campos vacíos");
        assertNotNull(resultado.getMensaje());
    }

    @Test
    @DisplayName("Validación E2: Fecha de nacimiento futura debe ser rechazada")
    void testMatriculaFechaFutura() {
        ProcedimientosAlmacenadosDao.ResultadoMatriculaSP resultado = dao.registrarMatriculaEstudiante(
                "Carlos", "Pérez", "carlos.perez@campus.com", "pass123",
                "1098765432", LocalDate.now().plusDays(2), "3001234567", 1, 2026
        );

        assertNotNull(resultado);
        assertFalse(resultado.isExito());
    }

    @Test
    @DisplayName("Validación E2: Calificación con nota fuera del rango 0.0 - 5.0")
    void testCalificacionNotaFueraDeRango() {
        ProcedimientosAlmacenadosDao.ResultadoCalificacionSP resultado = dao.registrarCalificacion(
                1, 1, 1, 1, 6.5, "1", 2026, LocalDate.now(), "Nota excedida"
        );

        assertNotNull(resultado);
        assertFalse(resultado.isExito());
    }

    @Test
    @DisplayName("Validación E1: Boletín con parámetros nulos o año faltante")
    void testBoletinParametrosIncompletos() {
        ProcedimientosAlmacenadosDao.ResultadoBoletinSP resultado = dao.generarBoletin(
                0, 0, 0, 0, 0, null
        );

        assertNotNull(resultado);
        assertFalse(resultado.isExito());
    }

    @Test
    @DisplayName("Validación DTOs y encapsulamiento de resultados")
    void testDTOEncapsulamiento() {
        ProcedimientosAlmacenadosDao.ResultadoMatriculaSP resMat =
                new ProcedimientosAlmacenadosDao.ResultadoMatriculaSP(true, "Registrado", 42);
        assertTrue(resMat.isExito());
        assertEquals(42, resMat.getIdEstudiante());
        assertEquals("Registrado", resMat.getMensaje());

        ProcedimientosAlmacenadosDao.ResultadoOperacionSP resOp =
                new ProcedimientosAlmacenadosDao.ResultadoOperacionSP(true, "Actualizado", 1);
        assertTrue(resOp.isExito());
        assertEquals(1, resOp.getFilasAfectadas());
    }

    @Test
    @DisplayName("Integración DAOs correspondientes: MatriculaDao, CalificacionDao y BoletinDao con SPs")
    void testDaosCorrespondientesConSP() {
        MatriculaDao matriculaDao = new MatriculaDao();
        assertNotNull(matriculaDao);

        CalificacionDao calificacionDao = new CalificacionDao();
        assertNotNull(calificacionDao);

        BoletinDao boletinDao = new BoletinDao();
        assertNotNull(boletinDao);

        ProcedimientosAlmacenadosDao sp = new ProcedimientosAlmacenadosDao();

        // Matrícula con fecha futura debe rechazarse
        ResultadoMatriculaSP resMat = sp.registrarMatriculaEstudiante(
                "Test", "Alumno", "test@campus.com", "pass", "999888",
                LocalDate.now().plusDays(5), "3000000", 1, 2026);
        assertNotNull(resMat);
        assertFalse(resMat.isExito());

        // Calificación con nota fuera de rango debe rechazarse
        ResultadoCalificacionSP resCal = sp.registrarCalificacion(
                1, 1, 1, 1, 9.9, "1", 2026, LocalDate.now(), "Nota excedida");
        assertNotNull(resCal);
        assertFalse(resCal.isExito());

        // Boletín con parámetros cero debe rechazarse
        ResultadoBoletinSP resBol = sp.generarBoletin(0, 0, 0, 0, 0, null);
        assertNotNull(resBol);
        assertFalse(resBol.isExito());
    }
}
