package com.integrador.campus.service;

import com.integrador.campus.dao.MatriculaDao;
import com.integrador.campus.dao.UsuarioDao;

import java.sql.SQLException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Capa Service para el módulo de Inicio (Dashboard).
 * Aplica control de acceso por rol antes de consultar métricas en la base de datos:
 * - ADMIN: obtiene conteo de todos los roles, total de usuarios y matrículas activas.
 * - REGISTRO_ACADEMICO: obtiene únicamente conteo de docentes, estudiantes y matrículas activas.
 * - Otros roles (DOCENTE, ESTUDIANTE, PADRE): no ejecuta consultas a la BD.
 */
public class InicioService {

    private final UsuarioDao usuarioDao;
    private final MatriculaDao matriculaDao;

    /** Constructor estándar para producción. */
    public InicioService() {
        this(new UsuarioDao(), new MatriculaDao());
    }

    /** Constructor con inyección de dependencias para pruebas unitarias. */
    public InicioService(UsuarioDao usuarioDao, MatriculaDao matriculaDao) {
        this.usuarioDao = usuarioDao;
        this.matriculaDao = matriculaDao;
    }

    /**
     * DTO inmutable con las métricas permitidas según el rol del usuario autenticado.
     */
    public static class ResumenInicioDTO {
        private final String tipoVista; // "ADMIN", "REGISTRO_ACADEMICO", "BIENVENIDA"
        private final Map<String, Integer> usuariosPorRol;
        private final int totalUsuarios;
        private final int totalMatriculados;

        public ResumenInicioDTO(String tipoVista, Map<String, Integer> usuariosPorRol,
                                int totalUsuarios, int totalMatriculados) {
            this.tipoVista = tipoVista;
            this.usuariosPorRol = usuariosPorRol != null ? usuariosPorRol : Collections.emptyMap();
            this.totalUsuarios = totalUsuarios;
            this.totalMatriculados = totalMatriculados;
        }

        public String getTipoVista() { return tipoVista; }
        public Map<String, Integer> getUsuariosPorRol() { return usuariosPorRol; }
        public int getTotalUsuarios() { return totalUsuarios; }
        public int getTotalMatriculados() { return totalMatriculados; }
    }

    /**
     * Consulta las métricas de inicio según el rol del usuario.
     * Si el rol no es ADMIN ni REGISTRO ACADEMICO, evita consultas innecesarias a la BD.
     */
    public ResumenInicioDTO obtenerResumenPorRol(String rol) throws SQLException {
        String rolNorm = rol != null ? rol.trim().toUpperCase() : "";

        if ("ADMIN".equals(rolNorm)) {
            Map<String, Integer> conteos = usuarioDao.contarUsuariosPorRol();
            int totalUsuarios = conteos.values().stream().mapToInt(Integer::intValue).sum();
            int totalMatriculados = matriculaDao.contarMatriculasActivas();
            return new ResumenInicioDTO("ADMIN", conteos, totalUsuarios, totalMatriculados);
        }

        if ("REGISTRO ACADEMICO".equals(rolNorm) || "REGISTRO_ACADEMICO".equals(rolNorm)) {
            Map<String, Integer> todos = usuarioDao.contarUsuariosPorRol();
            Map<String, Integer> filtrados = new LinkedHashMap<>();
            filtrados.put("DOCENTE", todos.getOrDefault("DOCENTE", 0));
            filtrados.put("ESTUDIANTE", todos.getOrDefault("ESTUDIANTE", 0));
            int totalMatriculados = matriculaDao.contarMatriculasActivas();
            return new ResumenInicioDTO("REGISTRO_ACADEMICO", filtrados, 0, totalMatriculados);
        }

        // Otros roles (DOCENTE, ESTUDIANTE, PADRE): sin consultas a BD
        return new ResumenInicioDTO("BIENVENIDA", Collections.emptyMap(), 0, 0);
    }
}
