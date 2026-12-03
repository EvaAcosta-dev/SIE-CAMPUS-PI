package com.integrador.campus.controller;

import com.integrador.campus.model.Convivencia;
import com.integrador.campus.service.ConvivenciaService;

import java.sql.SQLException;
import java.util.List;

/**
 * Controlador puente para Convivencia (delega en ConvivenciaService).
 */
public class ConvivenciaController {

    private final ConvivenciaService service = new ConvivenciaService();

    public boolean registrarConvivencia(Convivencia convivencia) {
        try {
            service.registrarConvivencia(convivencia);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean actualizarConvivencia(Convivencia convivencia) {
        try {
            service.actualizarConvivencia(convivencia);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public List<Convivencia> listarConvivencias(int idEstudiante) {
        try {
            return service.listarConvivencias(null);
        } catch (SQLException e) {
            return List.of();
        }
    }

    public boolean eliminarConvivencia(int id) {
        try {
            service.eliminarConvivencia(id);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
