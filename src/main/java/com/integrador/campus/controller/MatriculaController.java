package com.integrador.campus.controller;

import com.integrador.campus.model.Matricula;
import com.integrador.campus.service.MatriculaService;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Controlador puente para Matrículas (delega en MatriculaService).
 */
public class MatriculaController {

    private final MatriculaService service = new MatriculaService();

    public boolean registrarMatricula(Matricula m) {
        try {
            service.registrarMatricula(m);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean registrarMatriculaEstudianteSP(
            String nombre, String apellido, String correo, String contrasena,
            String numDocumento, LocalDate fechaNacimiento, String telefono,
            int idCurso, int anioLectivo) {
        try {
            service.registrarEstudianteYMatriculaSP(
                    nombre, apellido, correo, contrasena,
                    numDocumento, fechaNacimiento, telefono, idCurso, anioLectivo);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean actualizarMatricula(Matricula m) {
        try {
            service.actualizarMatricula(m);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public List<Matricula> listarMatriculas() {
        try {
            return service.listarMatriculas(null);
        } catch (SQLException e) {
            return List.of();
        }
    }

    public List<Matricula> buscarMatricula(String valor) {
        try {
            return service.listarMatriculas(valor);
        } catch (SQLException e) {
            return List.of();
        }
    }

    public boolean eliminarMatricula(int id) {
        try {
            service.eliminarMatricula(id);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
