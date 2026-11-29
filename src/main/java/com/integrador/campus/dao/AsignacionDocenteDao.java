package com.integrador.campus.dao;

import com.integrador.campus.config.BDConnection;
import com.integrador.campus.model.AsignacionDocente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la gestión de asignaciones académicas de docentes.
 * Responsable únicamente del acceso a datos (sin componentes visuales ni JOptionPane).
 */
public class AsignacionDocenteDao {

    /**
     * Inserta una nueva asignación docente-materia-curso.
     */
    public boolean registrarAsignacion(AsignacionDocente a) throws SQLException {
        String sql = "INSERT INTO asignacion_docente (id_docente, id_materia, id_curso, anio_lectivo, estado) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, a.getIdDocente());
            ps.setInt(2, a.getIdMateria());
            ps.setInt(3, a.getIdCurso());
            ps.setInt(4, a.getAnioLectivo());
            ps.setString(5, a.getEstado());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Actualiza una asignación docente existente.
     */
    public boolean actualizarAsignacion(AsignacionDocente a) throws SQLException {
        String sql = "UPDATE asignacion_docente SET id_docente=?, id_materia=?, id_curso=?, anio_lectivo=?, estado=? WHERE id_asignacion = ?";
        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, a.getIdDocente());
            ps.setInt(2, a.getIdMateria());
            ps.setInt(3, a.getIdCurso());
            ps.setInt(4, a.getAnioLectivo());
            ps.setString(5, a.getEstado());
            ps.setInt(6, a.getIdAsignacion());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Lista asignaciones con filtros opcionales de docente y año lectivo,
     * trayendo los nombres legibles de docente, materia y curso.
     */
    public List<AsignacionDocente> listarAsignaciones(int idDocente, int anioLectivo) throws SQLException {
        List<AsignacionDocente> lista = new ArrayList<>();
        String sql = "SELECT a.id_asignacion, a.id_docente, a.id_materia, a.id_curso, a.anio_lectivo, a.estado, a.fecha_asignacion, "
                   + "CONCAT(d.nombre, ' ', d.apellido) AS nombre_docente, "
                   + "m.nombre_materia AS nombre_materia, "
                   + "co.nombre_curso AS nombre_curso "
                   + "FROM asignacion_docente a "
                   + "INNER JOIN docente d ON a.id_docente = d.id_docente "
                   + "INNER JOIN materia m ON a.id_materia = m.id_materia "
                   + "INNER JOIN curso co ON a.id_curso = co.id_curso "
                   + (idDocente > 0 ? "WHERE a.id_docente = ? " : "")
                   + (anioLectivo > 0 ? (idDocente > 0 ? "AND " : "WHERE ") + "a.anio_lectivo = ? " : "")
                   + "ORDER BY a.id_asignacion DESC";

        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            int idx = 1;
            if (idDocente > 0) ps.setInt(idx++, idDocente);
            if (anioLectivo > 0) ps.setInt(idx++, anioLectivo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearAsignacion(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Busca asignaciones por coincidencia de texto en docente, materia, curso o estado.
     */
    public List<AsignacionDocente> buscarAsignaciones(String filtro) throws SQLException {
        List<AsignacionDocente> lista = new ArrayList<>();
        String sql = "SELECT a.id_asignacion, a.id_docente, a.id_materia, a.id_curso, a.anio_lectivo, a.estado, a.fecha_asignacion, "
                   + "CONCAT(d.nombre, ' ', d.apellido) AS nombre_docente, "
                   + "m.nombre_materia AS nombre_materia, "
                   + "co.nombre_curso AS nombre_curso "
                   + "FROM asignacion_docente a "
                   + "INNER JOIN docente d ON a.id_docente = d.id_docente "
                   + "INNER JOIN materia m ON a.id_materia = m.id_materia "
                   + "INNER JOIN curso co ON a.id_curso = co.id_curso "
                   + "WHERE CONCAT(d.nombre, ' ', d.apellido) LIKE ? "
                   + "OR m.nombre_materia LIKE ? OR co.nombre_curso LIKE ? OR a.estado LIKE ? "
                   + "ORDER BY a.id_asignacion DESC";

        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String b = "%" + (filtro != null ? filtro.trim() : "") + "%";
            ps.setString(1, b);
            ps.setString(2, b);
            ps.setString(3, b);
            ps.setString(4, b);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearAsignacion(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Verifica si ya existe una asignación igual para evitar duplicados.
     */
    public boolean existeAsignacion(int idDocente, int idMateria, int idCurso, int anioLectivo, int idExcluir) throws SQLException {
        String sql = "SELECT COUNT(1) FROM asignacion_docente "
                   + "WHERE id_docente = ? AND id_materia = ? AND id_curso = ? AND anio_lectivo = ? AND id_asignacion <> ?";
        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idDocente);
            ps.setInt(2, idMateria);
            ps.setInt(3, idCurso);
            ps.setInt(4, anioLectivo);
            ps.setInt(5, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /**
     * Elimina una asignación docente por su identificador.
     */
    public boolean eliminarAsignacion(int idAsignacion) throws SQLException {
        String sql = "DELETE FROM asignacion_docente WHERE id_asignacion = ?";
        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idAsignacion);
            return ps.executeUpdate() > 0;
        }
    }

    private AsignacionDocente mapearAsignacion(ResultSet rs) throws SQLException {
        AsignacionDocente a = new AsignacionDocente();
        a.setIdAsignacion(rs.getInt("id_asignacion"));
        a.setIdDocente(rs.getInt("id_docente"));
        a.setIdMateria(rs.getInt("id_materia"));
        a.setIdCurso(rs.getInt("id_curso"));
        a.setAnioLectivo(rs.getInt("anio_lectivo"));
        a.setEstado(rs.getString("estado"));
        a.setFechaAsignacion(rs.getTimestamp("fecha_asignacion"));
        a.setNombreDocente(rs.getString("nombre_docente"));
        a.setNombreMateria(rs.getString("nombre_materia"));
        a.setNombreCurso(rs.getString("nombre_curso"));
        return a;
    }
}
