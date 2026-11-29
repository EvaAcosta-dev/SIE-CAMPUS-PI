package com.integrador.campus.dao;

import com.integrador.campus.config.BDConnection;
import com.integrador.campus.dao.ProcedimientosAlmacenadosDao.ResultadoCalificacionSP;
import com.integrador.campus.dao.ProcedimientosAlmacenadosDao.ResultadoOperacionSP;
import com.integrador.campus.model.Calificacion;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la gestión de calificaciones académicas.
 * Responsable únicamente del acceso a datos (sin componentes visuales ni JOptionPane).
 */
public class CalificacionDao {

    /**
     * Registra una calificación ejecutando el procedimiento almacenado sp_registrar_calificacion (RF.12).
     */
    public ResultadoCalificacionSP registrarCalificacionSP(int idUsuarioDocente, Calificacion cal) throws SQLException {
        String sql = "{CALL sp_registrar_calificacion(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}";

        try (Connection con = BDConnection.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, idUsuarioDocente);
            cs.setInt(2, cal.getIdEstudiante());
            cs.setInt(3, cal.getIdMateria());
            cs.setInt(4, cal.getIdCurso());
            cs.setDouble(5, cal.getNota());
            cs.setString(6, cal.getPeriodo());
            cs.setInt(7, cal.getAnioLectivo());
            cs.setDate(8, new Date(System.currentTimeMillis()));
            cs.setString(9, cal.getObservacion());

            cs.registerOutParameter(10, Types.INTEGER); // p_id_calificacion
            cs.registerOutParameter(11, Types.VARCHAR); // p_mensaje
            cs.registerOutParameter(12, Types.INTEGER); // p_estado

            cs.execute();

            int idGenerado = cs.getInt(10);
            Integer idCalificacion = cs.wasNull() ? null : idGenerado;
            String mensaje = cs.getString(11);
            int estado = cs.getInt(12);

            if (estado == 1 && idCalificacion != null) {
                cal.setIdCalificacion(idCalificacion);
            }

            return new ResultadoCalificacionSP(estado == 1, mensaje, idCalificacion);
        }
    }

    /**
     * Actualiza una calificación ejecutando el procedimiento almacenado sp_actualizar_calificacion.
     */
    public ResultadoOperacionSP actualizarCalificacionSP(int idCalificacion, double nuevaNota, String observacion) throws SQLException {
        String sql = "{CALL sp_actualizar_calificacion(?, ?, ?, ?, ?, ?)}";

        try (Connection con = BDConnection.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, idCalificacion);
            cs.setDouble(2, nuevaNota);
            cs.setString(3, observacion);

            cs.registerOutParameter(4, Types.INTEGER); // p_filas_afectadas
            cs.registerOutParameter(5, Types.VARCHAR); // p_mensaje
            cs.registerOutParameter(6, Types.INTEGER); // p_estado

            cs.execute();

            int filas = cs.getInt(4);
            String mensaje = cs.getString(5);
            int estado = cs.getInt(6);

            return new ResultadoOperacionSP(estado == 1, mensaje, filas);
        }
    }

    /**
     * Inserta directamente una calificación en la tabla calificacion.
     */
    public boolean registrarCalificacion(Calificacion cal) throws SQLException {
        String sql = "INSERT INTO calificacion (id_estudiante, id_materia, id_curso, nota, periodo, anio_lectivo, observacion) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, cal.getIdEstudiante());
            ps.setInt(2, cal.getIdMateria());
            ps.setInt(3, cal.getIdCurso());
            ps.setDouble(4, cal.getNota());
            ps.setString(5, cal.getPeriodo());
            ps.setInt(6, cal.getAnioLectivo());
            ps.setString(7, cal.getObservacion());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Actualiza nota, periodo y observación de una calificación existente.
     */
    public boolean actualizarCalificacion(Calificacion cal) throws SQLException {
        String sql = "UPDATE calificacion SET nota=?, periodo=?, observacion=? WHERE id_calificacion = ?";
        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, cal.getNota());
            ps.setString(2, cal.getPeriodo());
            ps.setString(3, cal.getObservacion());
            ps.setInt(4, cal.getIdCalificacion());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Lista las calificaciones de un estudiante en un año lectivo específico.
     */
    public List<Calificacion> listarCalificaciones(int idEstudiante, int anioLectivo) throws SQLException {
        List<Calificacion> lista = new ArrayList<>();
        String sql = "SELECT c.id_calificacion, c.id_estudiante, c.id_materia, c.id_curso, c.nota, "
                   + "c.periodo, c.anio_lectivo, c.observacion, c.fechaRegistro, "
                   + "CONCAT(e.nombre, ' ', e.apellido) AS nombre_estudiante, "
                   + "m.nombre_materia AS nombre_materia, "
                   + "co.nombre_curso AS nombre_curso "
                   + "FROM calificacion c "
                   + "INNER JOIN estudiante e ON c.id_estudiante = e.id_estudiante "
                   + "INNER JOIN materia m ON c.id_materia = m.id_materia "
                   + "INNER JOIN curso co ON c.id_curso = co.id_curso "
                   + "WHERE c.id_estudiante = ? AND c.anio_lectivo = ? "
                   + "ORDER BY m.nombre_materia, c.periodo";
        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEstudiante);
            ps.setInt(2, anioLectivo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearCalificacion(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Lista las calificaciones por estudiante, año lectivo y periodo (usado para generar PDF de boletín).
     */
    public List<Calificacion> listarCalificacionesPorPeriodo(int idEstudiante, int anioLectivo, String periodo) throws SQLException {
        List<Calificacion> lista = new ArrayList<>();
        String sql = "SELECT c.id_calificacion, c.id_estudiante, c.id_materia, c.id_curso, c.nota, "
                   + "c.periodo, c.anio_lectivo, c.observacion, c.fechaRegistro, "
                   + "CONCAT(e.nombre, ' ', e.apellido) AS nombre_estudiante, "
                   + "m.nombre_materia AS nombre_materia, "
                   + "co.nombre_curso AS nombre_curso "
                   + "FROM calificacion c "
                   + "INNER JOIN estudiante e ON c.id_estudiante = e.id_estudiante "
                   + "INNER JOIN materia m ON c.id_materia = m.id_materia "
                   + "INNER JOIN curso co ON c.id_curso = co.id_curso "
                   + "WHERE c.id_estudiante = ? AND c.anio_lectivo = ? AND c.periodo = ? "
                   + "ORDER BY m.nombre_materia";
        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEstudiante);
            ps.setInt(2, anioLectivo);
            ps.setString(3, periodo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearCalificacion(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Lista las calificaciones filtradas por materia, curso y año lectivo.
     */
    public List<Calificacion> listarCalificacionesPorMateria(int idMateria, int idCurso, int anioLectivo) throws SQLException {
        List<Calificacion> lista = new ArrayList<>();
        String sql = "SELECT c.id_calificacion, c.id_estudiante, c.id_materia, c.id_curso, c.nota, "
                   + "c.periodo, c.anio_lectivo, c.observacion, c.fechaRegistro, "
                   + "CONCAT(e.nombre, ' ', e.apellido) AS nombre_estudiante, "
                   + "m.nombre_materia AS nombre_materia, "
                   + "co.nombre_curso AS nombre_curso "
                   + "FROM calificacion c "
                   + "INNER JOIN estudiante e ON c.id_estudiante = e.id_estudiante "
                   + "INNER JOIN materia m ON c.id_materia = m.id_materia "
                   + "INNER JOIN curso co ON c.id_curso = co.id_curso "
                   + "WHERE c.id_materia = ? AND c.id_curso = ? AND c.anio_lectivo = ? "
                   + "ORDER BY e.apellido, e.nombre";
        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idMateria);
            ps.setInt(2, idCurso);
            ps.setInt(3, anioLectivo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearCalificacion(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Lista todas las calificaciones con filtro opcional por nombre de estudiante, materia, curso o periodo.
     */
    public List<Calificacion> listarTodas(String filtro) throws SQLException {
        List<Calificacion> lista = new ArrayList<>();
        boolean tieneFiltro = filtro != null && !filtro.trim().isEmpty();
        String sql = "SELECT c.id_calificacion, c.id_estudiante, c.id_materia, c.id_curso, c.nota, "
                   + "c.periodo, c.anio_lectivo, c.observacion, c.fechaRegistro, "
                   + "CONCAT(e.nombre, ' ', e.apellido) AS nombre_estudiante, "
                   + "m.nombre_materia AS nombre_materia, "
                   + "co.nombre_curso AS nombre_curso "
                   + "FROM calificacion c "
                   + "INNER JOIN estudiante e ON c.id_estudiante = e.id_estudiante "
                   + "INNER JOIN materia m ON c.id_materia = m.id_materia "
                   + "INNER JOIN curso co ON c.id_curso = co.id_curso ";
        if (tieneFiltro) {
            sql += "WHERE CONCAT(e.nombre, ' ', e.apellido) LIKE ? "
                 + "OR m.nombre_materia LIKE ? OR co.nombre_curso LIKE ? OR c.periodo LIKE ? ";
        }
        sql += "ORDER BY c.id_calificacion DESC";

        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (tieneFiltro) {
                String b = "%" + filtro.trim() + "%";
                for (int i = 1; i <= 4; i++) {
                    ps.setString(i, b);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearCalificacion(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Elimina una calificación por su identificador.
     */
    public boolean eliminarCalificacion(int idCalificacion) throws SQLException {
        String sql = "DELETE FROM calificacion WHERE id_calificacion = ?";
        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCalificacion);
            return ps.executeUpdate() > 0;
        }
    }

    private Calificacion mapearCalificacion(ResultSet rs) throws SQLException {
        Calificacion c = new Calificacion();
        c.setIdCalificacion(rs.getInt("id_calificacion"));
        c.setIdEstudiante(rs.getInt("id_estudiante"));
        c.setIdMateria(rs.getInt("id_materia"));
        c.setIdCurso(rs.getInt("id_curso"));
        c.setNota(rs.getDouble("nota"));
        c.setPeriodo(rs.getString("periodo"));
        c.setAnioLectivo(rs.getInt("anio_lectivo"));
        c.setObservacion(rs.getString("observacion"));
        c.setFechaRegistro(rs.getTimestamp("fechaRegistro"));
        c.setNombreEstudiante(rs.getString("nombre_estudiante"));
        c.setNombreMateria(rs.getString("nombre_materia"));
        c.setNombreCurso(rs.getString("nombre_curso"));
        return c;
    }
}
