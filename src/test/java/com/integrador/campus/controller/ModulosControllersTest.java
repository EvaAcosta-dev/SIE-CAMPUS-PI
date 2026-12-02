package com.integrador.campus.controller;

import com.integrador.campus.model.AsignacionDocente;
import com.integrador.campus.model.Asistencia;
import com.integrador.campus.model.Calificacion;
import com.integrador.campus.model.Convivencia;
import com.integrador.campus.model.Matricula;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias de los controladores de módulos académicos
 * verificando el manejo seguro de validaciones y excepciones.
 */
class ModulosControllersTest {

    @Test
    @DisplayName("MatriculaController rechaza datos inválidos retornando false")
    void testMatriculaControllerValidaciones() {
        MatriculaController ctrl = new MatriculaController();
        assertFalse(ctrl.registrarMatricula(null));
        assertFalse(ctrl.registrarMatricula(new Matricula()));
        assertFalse(ctrl.actualizarMatricula(new Matricula()));
        assertFalse(ctrl.eliminarMatricula(0));
    }

    @Test
    @DisplayName("AsignacionDocenteController rechaza datos inválidos retornando false")
    void testAsignacionDocenteControllerValidaciones() {
        AsignacionDocenteController ctrl = new AsignacionDocenteController();
        assertFalse(ctrl.registrarAsignacion(null));
        assertFalse(ctrl.registrarAsignacion(new AsignacionDocente()));
        assertFalse(ctrl.actualizarAsignacion(new AsignacionDocente()));
        assertFalse(ctrl.eliminarAsignacion(0));
    }

    @Test
    @DisplayName("CalificacionController y BoletinController rechazan datos inválidos retornando false")
    void testCalificacionYBoletinControllers() {
        CalificacionController calCtrl = new CalificacionController();
        Calificacion cal = new Calificacion();
        cal.setNota(9.9);
        assertFalse(calCtrl.registrarCalificacion(cal));
        assertFalse(calCtrl.actualizarCalificacion(cal));
        assertFalse(calCtrl.eliminarCalificacion(0));

        BoletinController bolCtrl = new BoletinController();
        assertFalse(bolCtrl.actualizarEstadoBoletin(0, ""));
        assertFalse(bolCtrl.eliminarBoletin(0));
    }

    @Test
    @DisplayName("AsistenciaController y ConvivenciaController rechazan datos inválidos retornando false")
    void testAsistenciaYConvivenciaControllers() {
        AsistenciaController asisCtrl = new AsistenciaController();
        assertFalse(asisCtrl.registrarAsistencia(null));
        assertFalse(asisCtrl.registrarAsistencia(new Asistencia()));

        ConvivenciaController convCtrl = new ConvivenciaController();
        assertFalse(convCtrl.registrarConvivencia(null));
        assertFalse(convCtrl.registrarConvivencia(new Convivencia()));
        assertFalse(convCtrl.eliminarConvivencia(0));
    }
}
