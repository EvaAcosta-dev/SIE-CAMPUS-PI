package com.integrador.campus.service;

import com.integrador.campus.dao.MatriculaDao;
import com.integrador.campus.dao.UsuarioDao;
import com.integrador.campus.service.InicioService.ResumenInicioDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para InicioService sin requerir conexión real a la base de datos.
 */
class InicioServiceTest {

    @Test
    @DisplayName("Rol ADMIN: consulta todos los roles y el total de estudiantes matriculados")
    void testObtenerResumenAdmin() throws SQLException {
        final int[] llamadasUsuario = {0};
        final int[] llamadasMatricula = {0};

        UsuarioDao usuarioDaoStub = new UsuarioDao() {
            @Override
            public Map<String, Integer> contarUsuariosPorRol() {
                llamadasUsuario[0]++;
                Map<String, Integer> conteos = new LinkedHashMap<>();
                conteos.put("ADMIN", 2);
                conteos.put("REGISTRO ACADEMICO", 1);
                conteos.put("DOCENTE", 10);
                conteos.put("ESTUDIANTE", 120);
                return conteos;
            }
        };

        MatriculaDao matriculaDaoStub = new MatriculaDao() {
            @Override
            public int contarMatriculasActivas() {
                llamadasMatricula[0]++;
                return 115;
            }
        };

        InicioService service = new InicioService(usuarioDaoStub, matriculaDaoStub);
        ResumenInicioDTO dto = service.obtenerResumenPorRol("ADMIN");

        assertEquals("ADMIN", dto.getTipoVista());
        assertEquals(133, dto.getTotalUsuarios());
        assertEquals(115, dto.getTotalMatriculados());
        assertEquals(4, dto.getUsuariosPorRol().size());
        assertEquals(1, llamadasUsuario[0]);
        assertEquals(1, llamadasMatricula[0]);
    }

    @Test
    @DisplayName("Rol REGISTRO_ACADEMICO: solo habilita conteo de docentes, estudiantes y matriculados")
    void testObtenerResumenRegistroAcademico() throws SQLException {
        final int[] llamadasUsuario = {0};
        final int[] llamadasMatricula = {0};

        UsuarioDao usuarioDaoStub = new UsuarioDao() {
            @Override
            public Map<String, Integer> contarUsuariosPorRol() {
                llamadasUsuario[0]++;
                Map<String, Integer> conteos = new LinkedHashMap<>();
                conteos.put("ADMIN", 2);
                conteos.put("DOCENTE", 10);
                conteos.put("ESTUDIANTE", 120);
                return conteos;
            }
        };

        MatriculaDao matriculaDaoStub = new MatriculaDao() {
            @Override
            public int contarMatriculasActivas() {
                llamadasMatricula[0]++;
                return 115;
            }
        };

        InicioService service = new InicioService(usuarioDaoStub, matriculaDaoStub);
        ResumenInicioDTO dto = service.obtenerResumenPorRol("REGISTRO_ACADEMICO");

        assertEquals("REGISTRO_ACADEMICO", dto.getTipoVista());
        assertEquals(2, dto.getUsuariosPorRol().size());
        assertFalse(dto.getUsuariosPorRol().containsKey("ADMIN"));
        assertEquals(10, dto.getUsuariosPorRol().get("DOCENTE"));
        assertEquals(120, dto.getUsuariosPorRol().get("ESTUDIANTE"));
        assertEquals(115, dto.getTotalMatriculados());
        assertEquals(1, llamadasUsuario[0]);
        assertEquals(1, llamadasMatricula[0]);
    }

    @Test
    @DisplayName("Rol DOCENTE / ESTUDIANTE: oculta tarjetas y NO ejecuta consultas a la base de datos")
    void testObtenerResumenOtrosRolesNoConsultaBD() throws SQLException {
        final int[] llamadasUsuario = {0};
        final int[] llamadasMatricula = {0};

        UsuarioDao usuarioDaoStub = new UsuarioDao() {
            @Override
            public Map<String, Integer> contarUsuariosPorRol() {
                llamadasUsuario[0]++;
                return Map.of();
            }
        };

        MatriculaDao matriculaDaoStub = new MatriculaDao() {
            @Override
            public int contarMatriculasActivas() {
                llamadasMatricula[0]++;
                return 0;
            }
        };

        InicioService service = new InicioService(usuarioDaoStub, matriculaDaoStub);

        ResumenInicioDTO dtoDocente = service.obtenerResumenPorRol("DOCENTE");
        assertEquals("BIENVENIDA", dtoDocente.getTipoVista());
        assertTrue(dtoDocente.getUsuariosPorRol().isEmpty());

        ResumenInicioDTO dtoEstudiante = service.obtenerResumenPorRol("ESTUDIANTE");
        assertEquals("BIENVENIDA", dtoEstudiante.getTipoVista());

        assertEquals(0, llamadasUsuario[0], "No debe consultar UsuarioDao para roles no administrativos");
        assertEquals(0, llamadasMatricula[0], "No debe consultar MatriculaDao para roles no administrativos");
    }
}
