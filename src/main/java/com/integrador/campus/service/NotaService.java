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
import java.time.LocalDate;
import java.util.List;

/**
 * Capa Service para el módulo de Notas / Calificaciones.
 * Valida rangos de calificación (0.0 a 5.0), aplica la Triple Validación
 * (Año ACTIVO, Periodo HABILITADO y fecha dentro del rango permitido),
 * gestiona la cascada Curso -> Estudiantes y delega al DAO / SP.
 */
public class NotaService {

    private final CalificacionDao calificacionDao;
    private final CursoDao cursoDao;
    private final EstudianteDao estudianteDao;
    private final MateriaDao materiaDao;
    private final PeriodoDao periodoDao;
    private final AnioLectivoDao anioLectivoDao;

    /** Constructor estándar para producción. */
    public NotaService() {
        this(new CalificacionDao(), new CursoDao(), new EstudianteDao(),
                new MateriaDao(), new PeriodoDao(), new AnioLectivoDao());
    }

    /** Constructor con inyección de dependencias para pruebas unitarias. */
    public NotaService(CalificacionDao calificacionDao, CursoDao cursoDao, EstudianteDao estudianteDao,
                       MateriaDao materiaDao, PeriodoDao periodoDao, AnioLectivoDao anioLectivoDao) {
        this.calificacionDao = calificacionDao;
        this.cursoDao = cursoDao;
        this.estudianteDao = estudianteDao;
        this.materiaDao = materiaDao;
        this.periodoDao = periodoDao;
        this.anioLectivoDao = anioLectivoDao;
    }

    /**
     * Registra una calificación validando las reglas de negocio.
     * Si se indica idUsuarioDocente > 0, intenta invocar el procedimiento almacenado sp_registrar_calificacion.
     */
    public void registrarCalificacion(Calificacion cal, int idUsuarioDocente) throws Exception {
        validarCalificacion(cal);
        validarVentanaCargaNotas(cal.getAnioLectivo(), cal.getPeriodo(), LocalDate.now());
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
        validarVentanaCargaNotas(cal.getAnioLectivo(), cal.getPeriodo(), LocalDate.now());
        if (!calificacionDao.registrarCalificacion(cal)) {
            throw new Exception("No fue posible registrar la calificación.");
        }
    }

    /**
     * Actualiza una calificación existente validando que la nota esté entre 0.0 y 5.0
     * y cumpliendo la Triple Validación de ventana de carga.
     */
    public void actualizarCalificacion(Calificacion cal) throws Exception {
        if (cal == null || cal.getIdCalificacion() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar una calificación de la tabla.");
        }
        validarRangoNota(cal.getNota());
        validarVentanaCargaNotas(cal.getAnioLectivo(), cal.getPeriodo(), LocalDate.now());
        try {
            ResultadoOperacionSP res = calificacionDao.actualizarCalificacionSP(
                    cal.getIdCalificacion(), cal.getNota(), cal.getObservacion());
            if (res.isExito()) {
                return;
            }
        } catch (SQLException ignored) {
            // Respaldo con actualización SQL directa si el SP no está cargado o tiene otra firma
        }
        if (!calificacionDao.actualizarCalificacion(cal)) {
            throw new Exception("No fue posible actualizar la calificación.");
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
     * Lista calificaciones aplicando las reglas de visibilidad por rol y los filtros de periodo/año.
     */
    public List<Calificacion> listarCalificacionesPorRol(
            String rol, int idUsuario, Integer idEstudiante,
            Integer idCurso, Integer anioLectivo, String periodo, String filtro) throws SQLException {
        return calificacionDao.listarPorRolYFiltros(
                rol, idUsuario, idEstudiante, idCurso, anioLectivo, periodo, filtro);
    }

    /**
     * Lista los cursos según el rol del usuario autenticado:
     * - DOCENTE: únicamente sus cursos con asignación activa.
     * - ESTUDIANTE: cursos donde está matriculado.
     * - ADMIN / REGISTRO ACADEMICO: todos los cursos.
     */
    public List<Cursos> listarCursosPorRol(String rol, int idUsuario) throws SQLException {
        String r = rol != null ? rol.trim().toUpperCase() : "";
        if ("DOCENTE".equals(r)) {
            return cursoDao.listarCursosPorUsuarioDocente(idUsuario);
        }
        if ("ESTUDIANTE".equals(r)) {
            Estudiante est = estudianteDao.buscarPorUsuario(idUsuario);
            return est != null ? cursoDao.listarCursosPorEstudiante(est.getIdEstudiante()) : List.of();
        }
        return cursoDao.listarCursos();
    }

    /**
     * Lista las materias según el rol y curso:
     * - DOCENTE: únicamente las materias asignadas al docente en ese curso.
     * - Otros roles: todas las materias.
     */
    public List<Materia> listarMateriasPorRolYCurso(String rol, int idUsuario, int idCurso) throws SQLException {
        String r = rol != null ? rol.trim().toUpperCase() : "";
        if ("DOCENTE".equals(r) && idCurso > 0) {
            return materiaDao.listarMateriasPorDocenteYCurso(idUsuario, idCurso);
        }
        return materiaDao.listarMaterias();
    }

    /**
     * Lista los estudiantes según el rol y curso:
     * - ESTUDIANTE: únicamente su propio registro.
     * - PADRE: únicamente sus hijos vinculados en rel_padre_estudiante.
     * - DOCENTE / ADMIN / REGISTRO ACADEMICO: estudiantes matriculados en el curso.
     */
    public List<Estudiante> listarEstudiantesPorRolYCurso(String rol, int idUsuario, int idCurso) throws SQLException {
        String r = rol != null ? rol.trim().toUpperCase() : "";
        if ("ESTUDIANTE".equals(r)) {
            Estudiante est = estudianteDao.buscarPorUsuario(idUsuario);
            return est != null ? List.of(est) : List.of();
        }
        if ("PADRE".equals(r)) {
            return estudianteDao.listarHijosPorUsuarioPadre(idUsuario);
        }
        return listarEstudiantesPorCurso(idCurso);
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

    /**
     * Triple Validación de regla de negocio estricta para carga/edición de notas:
     * 1. El Año lectivo debe estar en estado ACTIVO.
     * 2. El Periodo académico debe estar HABILITADO (activo = true).
     * 3. La fecha actual debe estar estrictamente dentro del rango [fecha_inicio, fecha_fin].
     */
    public void validarVentanaCargaNotas(int anioLectivo, String nombrePeriodo, LocalDate fechaActual) throws SQLException {
        if (anioLectivo <= 0 || nombrePeriodo == null || nombrePeriodo.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe indicar el año lectivo y el periodo académico.");
        }

        // 1. Validar que el Año lectivo exista y esté en estado ACTIVO
        AnioLectivo anioObj = anioLectivoDao.listaAnioLectivos(String.valueOf(anioLectivo)).stream()
                .filter(a -> a.getAnio() == anioLectivo)
                .findFirst()
                .orElse(null);

        if (anioObj == null || !"ACTIVO".equalsIgnoreCase(anioObj.getEstado())) {
            throw new IllegalArgumentException("Operación bloqueada: el año lectivo " + anioLectivo + " no se encuentra en estado ACTIVO.");
        }

        // 2. Validar que el Periodo exista para ese año y esté HABILITADO (activo = true)
        Periodo periodoObj = periodoDao.listarPeriodos().stream()
                .filter(p -> p.getAnio() == anioLectivo && nombrePeriodo.trim().equalsIgnoreCase(p.getNombrePeriodo()))
                .findFirst()
                .orElse(null);

        if (periodoObj == null || !periodoObj.isActivo()) {
            throw new IllegalArgumentException("Operación bloqueada: el periodo '" + nombrePeriodo + "' no está habilitado para carga de notas.");
        }

        // 3. Validar que la fecha actual esté dentro del rango [fecha_inicio, fecha_fin]
        LocalDate inicio = periodoObj.getFecha_inicio();
        LocalDate fin = periodoObj.getFecha_fin();
        if (inicio == null || fin == null || fechaActual.isBefore(inicio) || fechaActual.isAfter(fin)) {
            throw new IllegalArgumentException("Operación bloqueada: la fecha actual (" + fechaActual
                    + ") está fuera del rango permitido (" + inicio + " a " + fin + ") para el periodo '" + nombrePeriodo + "'.");
        }
    }
}
