package com.integrador.campus.controller;

import com.integrador.campus.dao.AsistenciaDao;
import com.integrador.campus.model.Asistencia;
import com.integrador.campus.service.AsistenciaService;

import java.sql.SQLException;
import java.util.List;

/**
 * Controlador puente para Asistencia (delega en AsistenciaService / AsistenciaDao).
 */
public class AsistenciaController {

    private final AsistenciaService service = new AsistenciaService();
    private final AsistenciaDao dao = new AsistenciaDao();

    public boolean registrarAsistencia(Asistencia asistencia) {
        try {
            service.registrarAsistencia(asistencia);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean actualizarAsistencia(Asistencia asistencia) {
        try {
            return dao.actualizarAsistencia(asistencia);
        } catch (SQLException e) {
            return false;
        }
    }

    public List<Asistencia> listarAsistencias(int idEstudiante, int idMateria, int idCurso) {
        try {
            return dao.listarAsistencias(idEstudiante, idMateria, idCurso);
        } catch (SQLException e) {
            return List.of();
        }
    }

    public boolean eliminarAsistencia(int id) {
        try {
            return dao.eliminarAsistencia(id);
        } catch (SQLException e) {
            return false;
        }
    }
}
