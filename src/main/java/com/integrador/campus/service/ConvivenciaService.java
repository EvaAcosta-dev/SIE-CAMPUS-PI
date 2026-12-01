package com.integrador.campus.service;

import com.integrador.campus.dao.ConvivenciaDao;
import com.integrador.campus.dao.CursoDao;
import com.integrador.campus.dao.DocenteDao;
import com.integrador.campus.dao.EstudianteDao;
import com.integrador.campus.model.Convivencia;
import com.integrador.campus.model.Cursos;
import com.integrador.campus.model.Docente;
import com.integrador.campus.model.Estudiante;

import java.sql.SQLException;
import java.util.List;

/**
 * Capa Service para el módulo de Convivencia Escolar.
 * Centraliza las validaciones de reportes disciplinarios y el filtro en cascada Curso -> Estudiantes.
 */
public class ConvivenciaService {

    private final ConvivenciaDao convivenciaDao = new ConvivenciaDao();
    private final CursoDao cursoDao = new CursoDao();
    private final EstudianteDao estudianteDao = new EstudianteDao();
    private final DocenteDao docenteDao = new DocenteDao();

    /**
     * Registra un reporte de convivencia validando obligatoriedad y valores permitidos.
     */
    public void registrarConvivencia(Convivencia c) throws Exception {
        validarConvivencia(c);
        if (!convivenciaDao.registrarConvivencia(c)) {
            throw new Exception("No fue posible registrar el reporte de convivencia.");
        }
    }

    /**
     * Actualiza un reporte de convivencia existente.
     */
    public void actualizarConvivencia(Convivencia c) throws Exception {
        if (c == null || c.getIdConvivencia() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar un reporte de convivencia de la tabla.");
        }
        validarConvivencia(c);
        if (!convivenciaDao.actualizarConvivencia(c)) {
            throw new Exception("No fue posible actualizar el reporte de convivencia.");
        }
    }

    /**
     * Elimina un reporte de convivencia por su ID.
     */
    public void eliminarConvivencia(int idConvivencia) throws Exception {
        if (idConvivencia <= 0) {
            throw new IllegalArgumentException("Identificador de convivencia inválido.");
        }
        if (!convivenciaDao.eliminarConvivencia(idConvivencia)) {
            throw new Exception("No fue posible eliminar el reporte de convivencia.");
        }
    }

    /**
     * Lista los reportes de convivencia aplicando visibilidad por rol:
     * - PADRE: únicamente reportes de sus hijos vinculados.
     * - Otros roles: todos los reportes filtrados por texto.
     */
    public List<Convivencia> listarConvivenciasPorRol(
            String rol, int idUsuario, Integer idEstudiante, String filtro) throws SQLException {
        if ("PADRE".equalsIgnoreCase(rol != null ? rol.trim() : "")) {
            return convivenciaDao.listarPorUsuarioPadre(idUsuario, idEstudiante, filtro);
        }
        return convivenciaDao.listarTodas(filtro);
    }

    /**
     * Lista los estudiantes según el rol (PADRE solo ve sus hijos vinculados).
     */
    public List<Estudiante> listarEstudiantesPorRolYCurso(String rol, int idUsuario, int idCurso) throws SQLException {
        if ("PADRE".equalsIgnoreCase(rol != null ? rol.trim() : "")) {
            return estudianteDao.listarHijosPorUsuarioPadre(idUsuario);
        }
        return listarEstudiantesPorCurso(idCurso);
    }

    /**
     * Lista los reportes de convivencia filtrando por texto si se proporciona.
     */
    public List<Convivencia> listarConvivencias(String filtro) throws SQLException {
        return convivenciaDao.listarTodas(filtro);
    }

    /**
     * Filtro en cascada (Curso -> Estudiantes): obtiene únicamente los estudiantes del curso seleccionado.
     */
    public List<Estudiante> listarEstudiantesPorCurso(int idCurso) throws SQLException {
        if (idCurso <= 0) {
            return List.of();
        }
        return estudianteDao.listarPorCurso(idCurso);
    }

    public List<Cursos> listarCursos() {
        return cursoDao.listarCursos();
    }

    /**
     * Obtiene los cursos filtrados por rol (DOCENTE solo ve sus cursos asignados).
     */
    public List<Cursos> listarCursosPorRol(String rol, int idUsuario) throws SQLException {
        if ("DOCENTE".equalsIgnoreCase(rol != null ? rol.trim() : "") && idUsuario > 0) {
            return cursoDao.listarCursosPorUsuarioDocente(idUsuario);
        }
        return cursoDao.listarCursos();
    }

    public List<Docente> listarDocentes() {
        return docenteDao.listarDocentes();
    }

    private void validarConvivencia(Convivencia c) {
        if (c == null) {
            throw new IllegalArgumentException("Los datos del reporte son obligatorios.");
        }
        if (c.getIdEstudiante() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar un estudiante.");
        }
        if (c.getIdDocente() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar el docente que reporta.");
        }
        if (c.getFechaReporte() == null) {
            throw new IllegalArgumentException("Debe indicar la fecha del reporte.");
        }
        if (c.getTipoFalta() == null || c.getTipoFalta().trim().isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar el tipo de falta.");
        }
        if (c.getObservacion() == null || c.getObservacion().trim().isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar una descripción u observación del hecho.");
        }
        if (c.getEstado() == null || c.getEstado().trim().isEmpty()) {
            c.setEstado("PENDIENTE");
        }
    }
}
