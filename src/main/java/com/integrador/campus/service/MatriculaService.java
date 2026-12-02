package com.integrador.campus.service;

import com.integrador.campus.dao.AnioLectivoDao;
import com.integrador.campus.dao.CursoDao;
import com.integrador.campus.dao.EstudianteDao;
import com.integrador.campus.dao.MatriculaDao;
import com.integrador.campus.dao.ProcedimientosAlmacenadosDao.ResultadoMatriculaSP;
import com.integrador.campus.model.AnioLectivo;
import com.integrador.campus.model.Cursos;
import com.integrador.campus.model.Estudiante;
import com.integrador.campus.model.Matricula;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Capa Service para el módulo de Matrículas.
 * Centraliza la lógica de negocio, validaciones de entrada y orquestación
 * entre la vista MatriculaPanel y los DAOs correspondientes.
 */
public class MatriculaService {

    private final MatriculaDao matriculaDao = new MatriculaDao();
    private final EstudianteDao estudianteDao = new EstudianteDao();
    private final CursoDao cursoDao = new CursoDao();
    private final AnioLectivoDao anioLectivoDao = new AnioLectivoDao();

    /**
     * Registra una matrícula para un estudiante ya existente, validando que no esté duplicada.
     */
    public void registrarMatricula(Matricula matricula) throws Exception {
        if (matricula == null) {
            throw new IllegalArgumentException("Los datos de matrícula son obligatorios.");
        }
        if (matricula.getIdEstudiante() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar un estudiante válido.");
        }
        if (matricula.getIdCurso() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar un curso válido.");
        }
        if (matricula.getEstado() == null || matricula.getEstado().trim().isEmpty()) {
            matricula.setEstado("ACTIVO");
        }
        if (matriculaDao.existeMatricula(matricula.getIdEstudiante(), matricula.getIdCurso())) {
            throw new IllegalArgumentException("El estudiante ya se encuentra matriculado en el curso seleccionado.");
        }
        if (!matriculaDao.registrarMatricula(matricula)) {
            throw new Exception("No fue posible registrar la matrícula en la base de datos.");
        }
    }

    /**
     * Registra estudiante nuevo y su matrícula de forma atómica mediante el procedimiento almacenado.
     */
    public ResultadoMatriculaSP registrarEstudianteYMatriculaSP(
            String nombre, String apellido, String correo, String contrasena,
            String numDocumento, LocalDate fechaNacimiento, String telefono,
            int idCurso, int anioLectivo) throws Exception {

        if (nombre == null || nombre.trim().isEmpty() ||
            apellido == null || apellido.trim().isEmpty() ||
            correo == null || correo.trim().isEmpty() ||
            numDocumento == null || numDocumento.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe diligenciar los campos obligatorios del estudiante.");
        }
        if (fechaNacimiento == null || !fechaNacimiento.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de nacimiento debe ser anterior a hoy.");
        }
        if (idCurso <= 0) {
            throw new IllegalArgumentException("Debe seleccionar un curso válido.");
        }

        ResultadoMatriculaSP res = matriculaDao.registrarMatriculaEstudianteSP(
                nombre, apellido, correo, contrasena, numDocumento,
                fechaNacimiento, telefono, idCurso, anioLectivo
        );
        if (!res.isExito()) {
            throw new IllegalArgumentException(res.getMensaje());
        }
        return res;
    }

    /**
     * Actualiza una matrícula existente previa validación de campos requeridos.
     */
    public void actualizarMatricula(Matricula matricula) throws Exception {
        if (matricula == null || matricula.getIdMatricula() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar una matrícula válida para actualizar.");
        }
        if (matricula.getIdEstudiante() <= 0 || matricula.getIdCurso() <= 0) {
            throw new IllegalArgumentException("El estudiante y el curso son obligatorios.");
        }
        if (!matriculaDao.actualizarMatricula(matricula)) {
            throw new Exception("No fue posible actualizar la matrícula.");
        }
    }

    /**
     * Elimina una matrícula por su identificador.
     */
    public void eliminarMatricula(int idMatricula) throws Exception {
        if (idMatricula <= 0) {
            throw new IllegalArgumentException("Identificador de matrícula inválido.");
        }
        if (!matriculaDao.eliminarMatricula(idMatricula)) {
            throw new Exception("No fue posible eliminar la matrícula seleccionada.");
        }
    }

    /**
     * Lista todas las matrículas o las filtra por coincidencia de texto.
     */
    public List<Matricula> listarMatriculas(String filtro) throws SQLException {
        if (filtro == null || filtro.trim().isEmpty()) {
            return matriculaDao.listarMatriculas();
        }
        return matriculaDao.buscarMatricula(filtro);
    }

    /**
     * Obtiene la lista completa de estudiantes para poblar el selector ComboBox.
     */
    public List<Estudiante> listarEstudiantes() throws SQLException {
        return estudianteDao.listar("");
    }

    /**
     * Obtiene la lista de cursos disponibles para poblar el selector ComboBox.
     */
    public List<Cursos> listarCursos() {
        return cursoDao.listarCursos();
    }

    /**
     * Obtiene los años lectivos registrados en el sistema.
     */
    public List<AnioLectivo> listarAniosLectivos() throws SQLException {
        return anioLectivoDao.listaAnioLectivos("");
    }

    /**
     * Obtiene el conteo total de estudiantes matriculados activos.
     */
    public int contarMatriculasActivas() throws SQLException {
        return matriculaDao.contarMatriculasActivas();
    }
}
