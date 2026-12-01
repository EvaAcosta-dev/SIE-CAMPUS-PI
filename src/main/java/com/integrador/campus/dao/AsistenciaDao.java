package com.integrador.campus.dao;

import com.integrador.campus.config.BDConnection;
import com.integrador.campus.model.Asistencia;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la gestión de asistencia escolar.
 * Responsable únicamente del acceso a datos (sin componentes visuales ni JOptionPane).
 */
public class AsistenciaDao {

    /**
     * Inserta un nuevo registro de asistencia.
     */
    public boolean registrarAsistencia(Asistencia a) throws SQLException {
        String sql = "INSERT INTO asistencia (id_estudiante, id_materia, id_curso, fecha_clase, estado, observacion) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, a.getIdEstudiante());
            ps.setInt(2, a.getIdMateria());
            ps.setInt(3, a.getIdCurso());
            ps.setDate(4, a.getFechaClase());
            ps.setString(5, a.getEstado());
            ps.setString(6, a.getObservacion());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Guarda o actualiza la asistencia de un estudiante para una materia, curso y fecha dados.
     * Evita registros duplicados cuando se toma lista más de una vez en el mismo día.
     */
    public void guardarOActualizarAsistencia(Asistencia a) throws SQLException {
        String sqlBuscar = "SELECT id_asistencia FROM asistencia "
                         + "WHERE id_estudiante = ? AND id_materia = ? AND id_curso = ? AND fecha_clase = ? LIMIT 1";
        try (Connection con = BDConnection.getConnection()) {
            Integer idExistente = null;
            try (PreparedStatement ps = con.prepareStatement(sqlBuscar)) {
                ps.setInt(1, a.getIdEstudiante());
                ps.setInt(2, a.getIdMateria());
                ps.setInt(3, a.getIdCurso());
                ps.setDate(4, a.getFechaClase());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        idExistente = rs.getInt("id_asistencia");
                    }
                }
            }

            if (idExistente != null) {
                String sqlUpdate = "UPDATE asistencia SET estado = ?, observacion = ? WHERE id_asistencia = ?";
                try (PreparedStatement ps = con.prepareStatement(sqlUpdate)) {
                    ps.setString(1, a.getEstado());
                    ps.setString(2, a.getObservacion());
                    ps.setInt(3, idExistente);
                    ps.executeUpdate();
                }
            } else {
                String sqlInsert = "INSERT INTO asistencia (id_estudiante, id_materia, id_curso, fecha_clase, estado, observacion) "
                                 + "VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sqlInsert)) {
                    ps.setInt(1, a.getIdEstudiante());
                    ps.setInt(2, a.getIdMateria());
                    ps.setInt(3, a.getIdCurso());
                    ps.setDate(4, a.getFechaClase());
                    ps.setString(5, a.getEstado());
                    ps.setString(6, a.getObservacion());
                    ps.executeUpdate();
                }
            }
        }
    }

    /**
     * Actualiza el estado y observación de un registro de asistencia existente.
     */
    public boolean actualizarAsistencia(Asistencia a) throws SQLException {
        String sql = "UPDATE asistencia SET estado=?, observacion=? WHERE id_asistencia = ?";
        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, a.getEstado());
            ps.setString(2, a.getObservacion());
            ps.setInt(3, a.getIdAsistencia());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Lista las asistencias de un estudiante en una materia y curso determinados.
     */
    public List<Asistencia> listarAsistencias(int idEstudiante, int idMateria, int idCurso) throws SQLException {
        List<Asistencia> lista = new ArrayList<>();
        String sql = "SELECT a.id_asistencia, a.id_estudiante, a.id_materia, a.id_curso, a.fecha_clase, a.estado, a.observacion, a.fechaRegistro, "
                   + "CONCAT(e.nombre, ' ', e.apellido) AS nombre_estudiante, "
                   + "m.nombre_materia AS nombre_materia, "
                   + "c.nombre_curso AS nombre_curso "
                   + "FROM asistencia a "
                   + "INNER JOIN estudiante e ON a.id_estudiante = e.id_estudiante "
                   + "INNER JOIN materia m ON a.id_materia = m.id_materia "
                   + "INNER JOIN curso c ON a.id_curso = c.id_curso "
                   + "WHERE a.id_estudiante = ? AND a.id_materia = ? AND a.id_curso = ? "
                   + "ORDER BY a.fecha_clase DESC";
        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEstudiante);
            ps.setInt(2, idMateria);
            ps.setInt(3, idCurso);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearAsistencia(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Lista la planilla de asistencia para un curso, materia y fecha específicos,
     * permitiendo filtrar por estado y texto de búsqueda de estudiante.
     */
    public List<Asistencia> listarPorCursoMateriaFecha(
            int idCurso, int idMateria, Date fecha, String estadoFiltro, String textoBusqueda) throws SQLException {

        List<Asistencia> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT a.id_asistencia, a.id_estudiante, a.id_materia, a.id_curso, a.fecha_clase, a.estado, a.observacion, a.fechaRegistro, ")
           .append("CONCAT(e.nombre, ' ', e.apellido) AS nombre_estudiante, ")
           .append("m.nombre_materia AS nombre_materia, ")
           .append("c.nombre_curso AS nombre_curso ")
           .append("FROM asistencia a ")
           .append("INNER JOIN estudiante e ON a.id_estudiante = e.id_estudiante ")
           .append("INNER JOIN materia m ON a.id_materia = m.id_materia ")
           .append("INNER JOIN curso c ON a.id_curso = c.id_curso ")
           .append("WHERE a.id_curso = ? AND a.id_materia = ? AND a.fecha_clase = ? ");

        boolean filtrarEstado = estadoFiltro != null && !"Todos".equalsIgnoreCase(estadoFiltro.trim()) && !estadoFiltro.trim().isEmpty();
        boolean filtrarTexto = textoBusqueda != null && !textoBusqueda.trim().isEmpty();

        if (filtrarEstado) {
            sql.append("AND a.estado = ? ");
        }
        if (filtrarTexto) {
            sql.append("AND CONCAT(e.nombre, ' ', e.apellido) LIKE ? ");
        }
        sql.append("ORDER BY e.apellido, e.nombre");

        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            int idx = 1;
            ps.setInt(idx++, idCurso);
            ps.setInt(idx++, idMateria);
            ps.setDate(idx++, fecha);
            if (filtrarEstado) {
                ps.setString(idx++, estadoFiltro.trim());
            }
            if (filtrarTexto) {
                ps.setString(idx++, "%" + textoBusqueda.trim() + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearAsistencia(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Elimina un registro de asistencia por su identificador.
     */
    public boolean eliminarAsistencia(int idAsistencia) throws SQLException {
        String sql = "DELETE FROM asistencia WHERE id_asistencia = ?";
        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idAsistencia);
            return ps.executeUpdate() > 0;
        }
    }

    private Asistencia mapearAsistencia(ResultSet rs) throws SQLException {
        Asistencia asis = new Asistencia();
        asis.setIdAsistencia(rs.getInt("id_asistencia"));
        asis.setIdEstudiante(rs.getInt("id_estudiante"));
        asis.setIdMateria(rs.getInt("id_materia"));
        asis.setIdCurso(rs.getInt("id_curso"));
        asis.setFechaClase(rs.getDate("fecha_clase"));
        asis.setEstado(rs.getString("estado"));
        asis.setObservacion(rs.getString("observacion"));
        asis.setFechaRegistro(rs.getTimestamp("fechaRegistro"));
        asis.setNombreEstudiante(rs.getString("nombre_estudiante"));
        asis.setNombreMateria(rs.getString("nombre_materia"));
        asis.setNombreCurso(rs.getString("nombre_curso"));
        return asis;
    }
}
