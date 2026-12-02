package com.integrador.campus.controller;

import com.integrador.campus.service.InicioService;
import com.integrador.campus.service.InicioService.ResumenInicioDTO;
import com.integrador.campus.view.Modulo.InicioPanel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para InicioController validando la delegación
 * entre InicioService e InicioPanel según el rol del usuario.
 */
class InicioControllerTest {

    @Test
    @DisplayName("Controlador ADMIN: invoca mostrarTarjetasAdmin en la vista")
    void testCargarInicioAdmin() {
        final int[] adminCalls = {0};
        final int[] bienvenidaCalls = {0};

        InicioPanel vistaSpy = new InicioPanel() {
            @Override
            public void mostrarTarjetasAdmin(Map<String, Integer> usuariosPorRol, int totalUsuarios, int totalMatriculados) {
                adminCalls[0]++;
            }
            @Override
            public void mostrarSoloBienvenida() {
                bienvenidaCalls[0]++;
            }
        };

        InicioService serviceStub = new InicioService() {
            @Override
            public ResumenInicioDTO obtenerResumenPorRol(String rol) {
                return new ResumenInicioDTO("ADMIN", Map.of("ADMIN", 1, "DOCENTE", 5), 6, 40);
            }
        };

        InicioController controller = new InicioController(vistaSpy, serviceStub);
        controller.cargarInicio("ADMIN");

        assertEquals(1, adminCalls[0]);
        assertEquals(0, bienvenidaCalls[0]);
    }

    @Test
    @DisplayName("Controlador REGISTRO_ACADEMICO: invoca mostrarTarjetasRegistroAcademico en la vista")
    void testCargarInicioRegistroAcademico() {
        final int[] regCalls = {0};
        final int[] bienvenidaCalls = {0};

        InicioPanel vistaSpy = new InicioPanel() {
            @Override
            public void mostrarTarjetasRegistroAcademico(int docentes, int estudiantes, int totalMatriculados) {
                regCalls[0]++;
                assertEquals(8, docentes);
                assertEquals(90, estudiantes);
                assertEquals(85, totalMatriculados);
            }
            @Override
            public void mostrarSoloBienvenida() {
                bienvenidaCalls[0]++;
            }
        };

        InicioService serviceStub = new InicioService() {
            @Override
            public ResumenInicioDTO obtenerResumenPorRol(String rol) {
                return new ResumenInicioDTO("REGISTRO_ACADEMICO", Map.of("DOCENTE", 8, "ESTUDIANTE", 90), 0, 85);
            }
        };

        InicioController controller = new InicioController(vistaSpy, serviceStub);
        controller.cargarInicio("REGISTRO_ACADEMICO");

        assertEquals(1, regCalls[0]);
        assertEquals(0, bienvenidaCalls[0]);
    }

    @Test
    @DisplayName("Controlador DOCENTE: invoca mostrarSoloBienvenida y oculta métricas")
    void testCargarInicioDocente() {
        final int[] adminCalls = {0};
        final int[] bienvenidaCalls = {0};

        InicioPanel vistaSpy = new InicioPanel() {
            @Override
            public void mostrarTarjetasAdmin(Map<String, Integer> usuariosPorRol, int totalUsuarios, int totalMatriculados) {
                adminCalls[0]++;
            }
            @Override
            public void mostrarSoloBienvenida() {
                bienvenidaCalls[0]++;
            }
        };

        InicioService serviceStub = new InicioService() {
            @Override
            public ResumenInicioDTO obtenerResumenPorRol(String rol) {
                return new ResumenInicioDTO("BIENVENIDA", Map.of(), 0, 0);
            }
        };

        InicioController controller = new InicioController(vistaSpy, serviceStub);
        controller.cargarInicio("DOCENTE");

        assertEquals(1, bienvenidaCalls[0]);
        assertEquals(0, adminCalls[0]);
    }
}
