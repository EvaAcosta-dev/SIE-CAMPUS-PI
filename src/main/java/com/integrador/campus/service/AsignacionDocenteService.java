package com.integrador.campus.service;

import com.integrador.campus.dao.AnioLectivoDao;
import com.integrador.campus.dao.AsignacionDocenteDao;
import com.integrador.campus.dao.CursoDao;
import com.integrador.campus.dao.DocenteDao;
import com.integrador.campus.dao.MateriaDao;
import com.integrador.campus.model.AnioLectivo;
import com.integrador.campus.model.AsignacionDocente;
import com.integrador.campus.model.Cursos;
import com.integrador.campus.model.Docente;
import com.integrador.campus.model.Materia;

import java.sql.SQLException;
import java.util.List;

/**
 * Capa Service para el módulo de Asignación Docente.
 * Gestiona las validaciones de carga académica y coordina los DAOs sin acoplar la vista.
 */
public class AsignacionDocenteService {

    private final AsignacionDocenteDao asignacionDao = new AsignacionDocenteDao();
    private final DocenteDao docenteDao = new DocenteDao();
    private final MateriaDao materiaDao = new MateriaDao();
    private final CursoDao cursoDao = new CursoDao();
    private final AnioLectivoDao anioLectivoDao = new AnioLectivoDao();

    /**
     * Registra una nueva asignación verificando obligatoriedad y evitando duplicados.
     */
    public void registrarAsignacion(AsignacionDocente asignacion) throws Exception {
        validarAsignacion(asignacion, 0);
        if (!asignacionDao.registrarAsignacion(asignacion)) {
            throw new Exception("No se pudo registrar la asignación docente.");
        }
    }

    /**
     * Actualiza una asignación docente existente previa validación de negocio.
     */
    public void actualizarAsignacion(AsignacionDocente asignacion) throws Exception {
        if (asignacion == null || asignacion.getIdAsignacion() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar una asignación válida para actualizar.");
        }
        validarAsignacion(asignacion, asignacion.getIdAsignacion());
        if (!asignacionDao.actualizarAsignacion(asignacion)) {
            throw new Exception("No se pudo actualizar la asignación docente.");
        }
    }

    /**
     * Elimina una asignación docente por su ID.
     */
    public void eliminarAsignacion(int idAsignacion) throws Exception {
        if (idAsignacion <= 0) {
            throw new IllegalArgumentException("Identificador de asignación inválido.");
        }
        if (!asignacionDao.eliminarAsignacion(idAsignacion)) {
            throw new Exception("No se pudo eliminar la asignación docente.");
        }
    }

    /**
     * Lista asignaciones aplicando filtro de búsqueda en tiempo real si se especifica.
     */
    public List<AsignacionDocente> listarAsignaciones(String filtro) throws SQLException {
        if (filtro == null || filtro.trim().isEmpty()) {
            return asignacionDao.listarAsignaciones(0, 0);
        }
        return asignacionDao.buscarAsignaciones(filtro);
    }

    /**
     * Obtiene los docentes disponibles para el ComboBox de asignación.
     */
    public List<Docente> listarDocentes() {
        return docenteDao.listarDocentes();
    }

    /**
     * Obtiene las materias registradas para el ComboBox.
     */
    public List<Materia> listarMaterias() {
        return materiaDao.listarMaterias();
    }

    /**
     * Obtiene los cursos registrados para el ComboBox.
     */
    public List<Cursos> listarCursos() {
        return cursoDao.listarCursos();
    }

    /**
     * Obtiene los años lectivos configurados en la base de datos.
     */
    public List<AnioLectivo> listarAniosLectivos() throws SQLException {
        return anioLectivoDao.listaAnioLectivos("");
    }

    private void validarAsignacion(AsignacionDocente a, int idExcluir) throws SQLException {
        if (a == null) {
            throw new IllegalArgumentException("Los datos de asignación son obligatorios.");
        }
        if (a.getIdDocente() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar un docente.");
        }
        if (a.getIdMateria() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar una materia.");
        }
        if (a.getIdCurso() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar un curso.");
        }
        if (a.getAnioLectivo() <= 0) {
            throw new IllegalArgumentException("Debe indicar un año lectivo válido.");
        }
        if (a.getEstado() == null || a.getEstado().trim().isEmpty()) {
            a.setEstado("ACTIVA");
        }
        if (asignacionDao.existeAsignacion(a.getIdDocente(), a.getIdMateria(), a.getIdCurso(), a.getAnioLectivo(), idExcluir)) {
            throw new IllegalArgumentException("El docente ya tiene asignada esta materia en el curso y año seleccionados.");
        }
    }
}
