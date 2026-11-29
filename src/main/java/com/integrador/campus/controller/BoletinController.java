package com.integrador.campus.controller;

import com.integrador.campus.dao.BoletinDao;
import com.integrador.campus.model.Boletin;
import com.integrador.campus.service.BoletinService;

import java.sql.SQLException;
import java.util.List;

/**
 * Controlador puente para Boletines (delega en BoletinService / BoletinDao).
 */
public class BoletinController {

    private final BoletinService service = new BoletinService();
    private final BoletinDao dao = new BoletinDao();

    public boolean generarBoletin(Boletin b) {
        try {
            return dao.generarBoletin(b);
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean generarBoletinSP(int idUsuario, int idRol, Boletin b) {
        try {
            service.generarBoletin(idUsuario, idRol, b.getIdEstudiante(), b.getIdCurso(), b.getAnioLectivo(), b.getPeriodo());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public List<Boletin> listarBoletines(int idEstudiante) {
        try {
            return dao.listarBoletines(idEstudiante);
        } catch (SQLException e) {
            return List.of();
        }
    }

    public List<Boletin> listarBoletinesSP(int idEstudiante) {
        try {
            return dao.listarBoletinesSP(idEstudiante);
        } catch (SQLException e) {
            return List.of();
        }
    }

    public boolean actualizarEstadoBoletin(int idBoletin, String estado) {
        try {
            service.actualizarEstadoBoletin(idBoletin, estado);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean eliminarBoletin(int id) {
        try {
            service.eliminarBoletin(id);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean eliminarBoletinSP(int id) {
        return eliminarBoletin(id);
    }
}
