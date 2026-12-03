package com.integrador.campus.service;

import com.integrador.campus.dao.AsistenciaDao;
import com.integrador.campus.dao.CursoDao;
import com.integrador.campus.dao.EstudianteDao;
import com.integrador.campus.dao.MateriaDao;
import com.integrador.campus.model.Asistencia;
import com.integrador.campus.model.Cursos;
import com.integrador.campus.model.Estudiante;
import com.integrador.campus.model.Materia;

import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

/**
 * Capa Service para el módulo de Asistencia Escolar.
 * Gestiona el filtro en cascada (Curso -> Estudiantes), el guardado masivo de planilla
 * y la validación de estados permitidos ('PRESENTE', 'AUSENTE', 'JUSTIFICADA').
 */
public class AsistenciaService {

    private final AsistenciaDao asistenciaDao = new AsistenciaDao();
    private final CursoDao cursoDao = new CursoDao();
    private final MateriaDao materiaDao = new MateriaDao();
    private final EstudianteDao estudianteDao = new EstudianteDao();

    /**
     * Registra o actualiza en lote toda la lista de asistencia de un curso/materia en una fecha.
     */
    public void registrarAsistenciaMasiva(List<Asistencia> registros) throws Exception {
        if (registros == null || registros.isEmpty()) {
            throw new IllegalArgumentException("No hay estudiantes en la lista para registrar asistencia.");
        }

        for (Asistencia a : registros) {
            validarAsistencia(a);
            asistenciaDao.guardarOActualizarAsistencia(a);
        }
    }

    /**
     * Registra una asistencia individual validada.
     */
    public void registrarAsistencia(Asistencia a) throws Exception {
        validarAsistencia(a);
        if (!asistenciaDao.registrarAsistencia(a)) {
            throw new Exception("No fue posible registrar la asistencia.");
        }
    }

    /**
     * Consulta la planilla de asistencia guardada para un curso, materia y fecha específicos.
     */
    public List<Asistencia> consultarPlanilla(
            int idCurso, int idMateria, Date fecha, String estadoFiltro, String textoBusqueda) throws SQLException {
        if (idCurso <= 0 || idMateria <= 0 || fecha == null) {
            return List.of();
        }
        return asistenciaDao.listarPorCursoMateriaFecha(idCurso, idMateria, fecha, estadoFiltro, textoBusqueda);
    }

    /**
     * Lista estudiantes del curso aplicando visibilidad por rol:
     * - PADRE: solo sus hijos vinculados.
     * - ESTUDIANTE: solo él mismo.
     * - DOCENTE / ADMIN: todos los estudiantes matriculados en el curso.
     */
    public List<Estudiante> listarEstudiantesPorRolYCurso(String rol, int idUsuario, int idCurso) throws SQLException {
        String r = rol != null ? rol.trim().toUpperCase() : "";
        if ("PADRE".equals(r)) {
            return estudianteDao.listarHijosPorUsuarioPadre(idUsuario);
        }
        if ("ESTUDIANTE".equals(r)) {
            Estudiante est = estudianteDao.buscarPorUsuario(idUsuario);
            return est != null ? List.of(est) : List.of();
        }
        return listarEstudiantesPorCurso(idCurso);
    }

    /**
     * Filtro en cascada (Curso -> Estudiantes): obtiene todos los estudiantes con matrícula activa en el curso.
     */
    public List<Estudiante> listarEstudiantesPorCurso(int idCurso) throws SQLException {
        if (idCurso <= 0) {
            return List.of();
        }
        return estudianteDao.listarPorCurso(idCurso);
    }

    /**
     * Obtiene los cursos registrados para el selector.
     */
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

    /**
     * Obtiene las materias registradas para el selector.
     */
    public List<Materia> listarMaterias() {
        return materiaDao.listarMaterias();
    }

    private void validarAsistencia(Asistencia a) {
        if (a == null) {
            throw new IllegalArgumentException("El registro de asistencia no puede ser nulo.");
        }
        if (a.getIdEstudiante() <= 0 || a.getIdMateria() <= 0 || a.getIdCurso() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar curso, materia y estudiante válidos.");
        }
        if (a.getFechaClase() == null) {
            throw new IllegalArgumentException("Debe seleccionar una fecha válida para la clase.");
        }
        if (a.getEstado() == null ||
            (!a.getEstado().equals("PRESENTE") && !a.getEstado().equals("AUSENTE") && !a.getEstado().equals("JUSTIFICADA"))) {
            throw new IllegalArgumentException("Estado de asistencia inválido. Valores permitidos: PRESENTE, AUSENTE o JUSTIFICADA.");
        }
    }
}
