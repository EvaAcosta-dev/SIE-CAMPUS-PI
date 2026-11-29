package com.integrador.campus.service;

import com.integrador.campus.dao.AnioLectivoDao;
import com.integrador.campus.dao.CalificacionDao;
import com.integrador.campus.dao.CursoDao;
import com.integrador.campus.dao.EstudianteDao;
import com.integrador.campus.dao.MateriaDao;
import com.integrador.campus.dao.PeriodoDao;
import com.integrador.campus.dao.ProcedimientosAlmacenadosDao.ResultadoCalificacionSP;
import com.integrador.campus.dao.ProcedimientosAlmacenadosDao.ResultadoOperacionSP;
import com.integrador.campus.model.AnioLectivo;
import com.integrador.campus.model.Calificacion;
import com.integrador.campus.model.Cursos;
import com.integrador.campus.model.Estudiante;
import com.integrador.campus.model.Materia;
import com.integrador.campus.model.Periodo;

import java.sql.SQLException;
import java.util.List;

/**
 * Capa Service para el módulo de Notas / Calificaciones.
 * Valida rangos de calificación (0.0 a 5.0), gestiona la cascada Curso -> Estudiantes
 * y delega las operaciones al DAO o Procedimientos Almacenados.
 */
public class NotaService {

    private final CalificacionDao calificacionDao = new CalificacionDao();
    private final CursoDao cursoDao = new CursoDao();
    private final EstudianteDao estudianteDao = new EstudianteDao();
    private final MateriaDao materiaDao = new MateriaDao();
    private final PeriodoDao periodoDao = new PeriodoDao();
    private final AnioLectivoDao anioLectivoDao = new AnioLectivoDao();

    /**
     * Registra una calificación validando las reglas de negocio.
     * Si se indica idUsuarioDocente > 0, intenta invocar el procedimiento almacenado sp_registrar_calificacion.
     */
    public void registrarCalificacion(Calificacion cal, int idUsuarioDocente) throws Exception {
        validarCalificacion(cal);
        if (idUsuarioDocente > 0) {
            ResultadoCalificacionSP res = calificacionDao.registrarCalificacionSP(idUsuarioDocente, cal);
            if (!res.isExito()) {
                throw new IllegalArgumentException(res.getMensaje());
            }
        } else {
            if (!calificacionDao.registrarCalificacion(cal)) {
                throw new Exception("No fue posible registrar la calificación.");
            }
        }
    }

    /**
     * Registra una calificación mediante inserción directa validada por el servicio.
     */
    public void registrarCalificacion(Calificacion cal) throws Exception {
        validarCalificacion(cal);
        if (!calificacionDao.registrarCalificacion(cal)) {
            throw new Exception("No fue posible registrar la calificación.");
        }
    }

    /**
     * Actualiza una calificación existente validando que la nota esté entre 0.0 y 5.0.
     */
    public void actualizarCalificacion(Calificacion cal) throws Exception {
        if (cal == null || cal.getIdCalificacion() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar una calificación de la tabla.");
        }
        validarRangoNota(cal.getNota());
        ResultadoOperacionSP res = calificacionDao.actualizarCalificacionSP(
                cal.getIdCalificacion(), cal.getNota(), cal.getObservacion());
        if (!res.isExito()) {
            // Respaldo con actualización estándar si el SP no estuviera cargado en la BD
            if (!calificacionDao.actualizarCalificacion(cal)) {
                throw new IllegalArgumentException(res.getMensaje());
            }
        }
    }

    /**
     * Elimina una calificación por su identificador.
     */
    public void eliminarCalificacion(int idCalificacion) throws Exception {
        if (idCalificacion <= 0) {
            throw new IllegalArgumentException("Identificador de calificación inválido.");
        }
        if (!calificacionDao.eliminarCalificacion(idCalificacion)) {
            throw new Exception("No fue posible eliminar la calificación.");
        }
    }

    /**
     * Lista todas las calificaciones o las filtra por estudiante, materia, curso o periodo.
     */
    public List<Calificacion> listarCalificaciones(String filtro) throws SQLException {
        return calificacionDao.listarTodas(filtro);
    }

    /**
     * Filtro en cascada (Curso -> Estudiantes): retorna únicamente los estudiantes matriculados en el curso.
     */
    public List<Estudiante> listarEstudiantesPorCurso(int idCurso) throws SQLException {
        if (idCurso <= 0) {
            return List.of();
        }
        return estudianteDao.listarPorCurso(idCurso);
    }

    /**
     * Obtiene los cursos disponibles para poblar el selector.
     */
    public List<Cursos> listarCursos() {
        return cursoDao.listarCursos();
    }

    /**
     * Obtiene las materias registradas en el sistema.
     */
    public List<Materia> listarMaterias() {
        return materiaDao.listarMaterias();
    }

    /**
     * Obtiene los periodos académicos registrados en la base de datos.
     */
    public List<Periodo> listarPeriodos() {
        return periodoDao.listarPeriodos();
    }

    /**
     * Obtiene los años lectivos disponibles.
     */
    public List<AnioLectivo> listarAniosLectivos() throws SQLException {
        return anioLectivoDao.listaAnioLectivos("");
    }

    private void validarCalificacion(Calificacion cal) {
        if (cal == null) {
            throw new IllegalArgumentException("Los datos de la calificación son obligatorios.");
        }
        if (cal.getIdCurso() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar un curso.");
        }
        if (cal.getIdEstudiante() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar un estudiante matriculado en el curso.");
        }
        if (cal.getIdMateria() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar una materia.");
        }
        if (cal.getPeriodo() == null || cal.getPeriodo().trim().isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar un periodo académico.");
        }
        if (cal.getAnioLectivo() <= 0) {
            throw new IllegalArgumentException("Debe indicar un año lectivo válido.");
        }
        validarRangoNota(cal.getNota());
    }

    private void validarRangoNota(double nota) {
        if (nota < 0.0 || nota > 5.0) {
            throw new IllegalArgumentException("La nota debe estar en el rango permitido de 0.0 a 5.0.");
        }
    }
}
