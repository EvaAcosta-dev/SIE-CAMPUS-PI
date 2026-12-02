package com.integrador.campus.dao;

import com.integrador.campus.config.BDConnection;
import com.integrador.campus.model.Convivencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la gestión de reportes de convivencia escolar.
 * Responsable únicamente del acceso a datos (sin componentes visuales ni JOptionPane).
 */
public class ConvivenciaDao {

    /**
     * Registra un nuevo reporte de convivencia en la base de datos.
     */
    public boolean registrarConvivencia(Convivencia convivencia) throws SQLException {
        String sql = "INSERT INTO convivencia (id_estudiante, id_docente, fecha_reporte, tipo_falta, observacion, medida_disciplinaria, estado) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, convivencia.getIdEstudiante());
            ps.setInt(2, convivencia.getIdDocente());
            ps.setDate(3, convivencia.getFechaReporte());
            ps.setString(4, convivencia.getTipoFalta());
            ps.setString(5, convivencia.getObservacion());
            ps.setString(6, convivencia.getMedidaDisciplinaria());
            ps.setString(7, convivencia.getEstado());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Actualiza un reporte de convivencia existente.
     */
    public boolean actualizarConvivencia(Convivencia convivencia) throws SQLException {
        String sql = "UPDATE convivencia SET id_estudiante=?, id_docente=?, fecha_reporte=?, tipo_falta=?, observacion=?, medida_disciplinaria=?, estado=? WHERE id_convivencia = ?";
        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, convivencia.getIdEstudiante());
            ps.setInt(2, convivencia.getIdDocente());
            ps.setDate(3, convivencia.getFechaReporte());
            ps.setString(4, convivencia.getTipoFalta());
            ps.setString(5, convivencia.getObservacion());
            ps.setString(6, convivencia.getMedidaDisciplinaria());
            ps.setString(7, convivencia.getEstado());
            ps.setInt(8, convivencia.getIdConvivencia());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Lista los reportes de convivencia asociados a un estudiante.
     */
    public List<Convivencia> listarConvivencias(int idEstudiante) throws SQLException {
        List<Convivencia> lista = new ArrayList<>();
        String sql = "SELECT c.id_convivencia, c.id_estudiante, c.id_docente, c.fecha_reporte, c.tipo_falta, "
                   + "c.observacion, c.medida_disciplinaria, c.estado, c.fechaRegistro, "
                   + "CONCAT(e.nombre, ' ', e.apellido) AS nombre_estudiante, "
                   + "CONCAT(d.nombre, ' ', d.apellido) AS nombre_docente "
                   + "FROM convivencia c "
                   + "INNER JOIN estudiante e ON c.id_estudiante = e.id_estudiante "
                   + "INNER JOIN docente d ON c.id_docente = d.id_docente "
                   + "WHERE c.id_estudiante = ? "
                   + "ORDER BY c.fecha_reporte DESC";
        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEstudiante);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearConvivencia(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Lista todos los reportes de convivencia con filtro opcional por estudiante, docente, tipo de falta o estado.
     */
    public List<Convivencia> listarTodas(String filtro) throws SQLException {
        List<Convivencia> lista = new ArrayList<>();
        boolean tieneFiltro = filtro != null && !filtro.trim().isEmpty();
        String sql = "SELECT c.id_convivencia, c.id_estudiante, c.id_docente, c.fecha_reporte, c.tipo_falta, "
                   + "c.observacion, c.medida_disciplinaria, c.estado, c.fechaRegistro, "
                   + "CONCAT(e.nombre, ' ', e.apellido) AS nombre_estudiante, "
                   + "CONCAT(d.nombre, ' ', d.apellido) AS nombre_docente "
                   + "FROM convivencia c "
                   + "INNER JOIN estudiante e ON c.id_estudiante = e.id_estudiante "
                   + "INNER JOIN docente d ON c.id_docente = d.id_docente ";
        if (tieneFiltro) {
            sql += "WHERE CONCAT(e.nombre, ' ', e.apellido) LIKE ? "
                 + "OR CONCAT(d.nombre, ' ', d.apellido) LIKE ? "
                 + "OR c.tipo_falta LIKE ? OR c.estado LIKE ? ";
        }
        sql += "ORDER BY c.id_convivencia DESC";

        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (tieneFiltro) {
                String bus = "%" + filtro.trim() + "%";
                for (int i = 1; i <= 4; i++) {
                    ps.setString(i, bus);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearConvivencia(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Lista únicamente los reportes de convivencia de los hijos vinculados al padre autenticado.
     */
    public List<Convivencia> listarPorUsuarioPadre(int idUsuarioPadre, Integer idEstudiante, String filtro) throws SQLException {
        List<Convivencia> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT c.id_convivencia, c.id_estudiante, c.id_docente, c.fecha_reporte, c.tipo_falta, ")
           .append("c.observacion, c.medida_disciplinaria, c.estado, c.fechaRegistro, ")
           .append("CONCAT(e.nombre, ' ', e.apellido) AS nombre_estudiante, ")
           .append("CONCAT(d.nombre, ' ', d.apellido) AS nombre_docente ")
           .append("FROM convivencia c ")
           .append("INNER JOIN estudiante e ON c.id_estudiante = e.id_estudiante ")
           .append("INNER JOIN docente d ON c.id_docente = d.id_docente ")
           .append("WHERE c.id_estudiante IN (")
           .append("SELECT r.id_estudiante FROM rel_padre_estudiante r ")
           .append("INNER JOIN padre p ON p.id_padre = r.id_padre WHERE p.id_usuario = ?) ");

        if (idEstudiante != null && idEstudiante > 0) {
            sql.append("AND c.id_estudiante = ? ");
        }
        if (filtro != null && !filtro.trim().isEmpty()) {
            sql.append("AND (CONCAT(e.nombre, ' ', e.apellido) LIKE ? OR c.tipo_falta LIKE ? OR c.estado LIKE ?) ");
        }
        sql.append("ORDER BY c.fecha_reporte DESC");

        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            int idx = 1;
            ps.setInt(idx++, idUsuarioPadre);
            if (idEstudiante != null && idEstudiante > 0) {
                ps.setInt(idx++, idEstudiante);
            }
            if (filtro != null && !filtro.trim().isEmpty()) {
                String bus = "%" + filtro.trim() + "%";
                ps.setString(idx++, bus);
                ps.setString(idx++, bus);
                ps.setString(idx++, bus);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearConvivencia(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Elimina un reporte de convivencia por su identificador.
     */
    public boolean eliminarConvivencia(int idConvivencia) throws SQLException {
        String sql = "DELETE FROM convivencia WHERE id_convivencia = ?";
        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idConvivencia);
            return ps.executeUpdate() > 0;
        }
    }

    private Convivencia mapearConvivencia(ResultSet rs) throws SQLException {
        Convivencia convivencia = new Convivencia();
        convivencia.setIdConvivencia(rs.getInt("id_convivencia"));
        convivencia.setIdEstudiante(rs.getInt("id_estudiante"));
        convivencia.setIdDocente(rs.getInt("id_docente"));
        convivencia.setFechaReporte(rs.getDate("fecha_reporte"));
        convivencia.setTipoFalta(rs.getString("tipo_falta"));
        convivencia.setObservacion(rs.getString("observacion"));
        convivencia.setMedidaDisciplinaria(rs.getString("medida_disciplinaria"));
        convivencia.setEstado(rs.getString("estado"));
        convivencia.setFechaRegistro(rs.getTimestamp("fechaRegistro"));
        convivencia.setNombreEstudiante(rs.getString("nombre_estudiante"));
        convivencia.setNombreDocente(rs.getString("nombre_docente"));
        return convivencia;
    }
}
