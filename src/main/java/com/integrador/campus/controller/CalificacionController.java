package com.integrador.campus.controller;

import com.integrador.campus.dao.CalificacionDao;
import com.integrador.campus.model.Calificacion;
import com.integrador.campus.service.NotaService;

import java.sql.SQLException;
import java.util.List;

/**
 * Controlador puente para Calificaciones (delega en NotaService / CalificacionDao).
 */
public class CalificacionController {

    private final NotaService service = new NotaService();
    private final CalificacionDao dao = new CalificacionDao();

    public boolean registrarCalificacion(Calificacion c) {
        try {
            service.registrarCalificacion(c);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean registrarCalificacionSP(int idUsuarioDocente, Calificacion c) {
        try {
            service.registrarCalificacion(c, idUsuarioDocente);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean actualizarCalificacion(Calificacion c) {
        try {
            service.actualizarCalificacion(c);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean actualizarCalificacionSP(int idCalificacion, double nuevaNota, String observacion) {
        try {
            Calificacion c = new Calificacion();
            c.setIdCalificacion(idCalificacion);
            c.setNota(nuevaNota);
            c.setObservacion(observacion);
            service.actualizarCalificacion(c);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public List<Calificacion> listarCalificaciones(int idEstudiante, int anioLectivo) {
        try {
            return dao.listarCalificaciones(idEstudiante, anioLectivo);
        } catch (SQLException e) {
            return List.of();
        }
    }

    public List<Calificacion> listarCalificacionesPorMateria(int idMateria, int idCurso, int anioLectivo) {
        try {
            return dao.listarCalificacionesPorMateria(idMateria, idCurso, anioLectivo);
        } catch (SQLException e) {
            return List.of();
        }
    }

    public boolean eliminarCalificacion(int id) {
        try {
            service.eliminarCalificacion(id);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
