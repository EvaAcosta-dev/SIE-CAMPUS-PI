package com.integrador.campus.controller;

import com.integrador.campus.model.AsignacionDocente;
import com.integrador.campus.service.AsignacionDocenteService;

import java.sql.SQLException;
import java.util.List;

/**
 * Controlador puente para Asignación Docente (delega en AsignacionDocenteService).
 */
public class AsignacionDocenteController {

    private final AsignacionDocenteService service = new AsignacionDocenteService();

    public boolean registrarAsignacion(AsignacionDocente a) {
        try {
            service.registrarAsignacion(a);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean actualizarAsignacion(AsignacionDocente a) {
        try {
            service.actualizarAsignacion(a);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public List<AsignacionDocente> listarAsignaciones(int idDocente, int anioLectivo) {
        try {
            return service.listarAsignaciones(null);
        } catch (SQLException e) {
            return List.of();
        }
    }

    public boolean eliminarAsignacion(int id) {
        try {
            service.eliminarAsignacion(id);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
