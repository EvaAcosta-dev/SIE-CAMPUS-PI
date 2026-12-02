package com.integrador.campus.dao;

import com.integrador.campus.config.BDConnection;
import com.integrador.campus.dao.ProcedimientosAlmacenadosDao.ResultadoMatriculaSP;
import com.integrador.campus.model.Matricula;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la gestión de matrículas escolares.
 * Responsable únicamente del acceso a datos (sin componentes visuales ni JOptionPane).
 */
public class MatriculaDao {

    /**
     * Ejecuta el procedimiento almacenado sp_registrar_matricula_estudiante (RF.10)
     * para crear usuario, estudiante y matrícula en una sola transacción atómica.
     */
    public ResultadoMatriculaSP registrarMatriculaEstudianteSP(
            String nombre, String apellido, String correo, String contrasena,
            String numDocumento, LocalDate fechaNacimiento, String telefono,
            int idCurso, int anioLectivo) throws SQLException {

        String sql = "{CALL sp_registrar_matricula_estudiante(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}";

        try (Connection con = BDConnection.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setString(1, nombre);
            cs.setString(2, apellido);
            cs.setString(3, correo);
            cs.setString(4, contrasena);
            cs.setString(5, numDocumento);
            cs.setDate(6, fechaNacimiento != null ? Date.valueOf(fechaNacimiento) : null);
            cs.setString(7, telefono);
            cs.setInt(8, idCurso);
            cs.setInt(9, anioLectivo);

            cs.registerOutParameter(10, Types.INTEGER); // p_id_estudiante
            cs.registerOutParameter(11, Types.VARCHAR); // p_mensaje
            cs.registerOutParameter(12, Types.INTEGER); // p_estado

            cs.execute();

            int idGenerado = cs.getInt(10);
            int idEstudiante = cs.wasNull() ? 0 : idGenerado;
            String mensaje = cs.getString(11);
            int estado = cs.getInt(12);

            return new ResultadoMatriculaSP(estado == 1, mensaje, idEstudiante);
        }
    }

    /**
     * Registra una matrícula directa para un estudiante ya existente en la base de datos.
     */
    public boolean registrarMatricula(Matricula matricula) throws SQLException {
        String sql = "INSERT INTO matricula (id_estudiante, id_curso, estado, observacion) VALUES (?, ?, ?, ?)";
        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, matricula.getIdEstudiante());
            ps.setInt(2, matricula.getIdCurso());
            ps.setString(3, matricula.getEstado());
            ps.setString(4, matricula.getObservacion());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Actualiza los datos de una matrícula existente.
     */
    public boolean actualizarMatricula(Matricula matricula) throws SQLException {
        String sql = "UPDATE matricula SET id_estudiante=?, id_curso=?, estado=?, observacion=? WHERE id_matricula = ?";
        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, matricula.getIdEstudiante());
            ps.setInt(2, matricula.getIdCurso());
            ps.setString(3, matricula.getEstado());
            ps.setString(4, matricula.getObservacion());
            ps.setInt(5, matricula.getIdMatricula());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Lista todas las matrículas incluyendo nombres legibles de estudiante y curso.
     */
    public List<Matricula> listarMatriculas() throws SQLException {
        List<Matricula> lista = new ArrayList<>();
        String sql = "SELECT m.id_matricula, m.id_estudiante, m.id_curso, m.estado, m.observacion, m.fecha_matricula, "
                   + "CONCAT(e.nombre, ' ', e.apellido) AS nombre_estudiante, "
                   + "c.nombre_curso AS nombre_curso "
                   + "FROM matricula m "
                   + "INNER JOIN estudiante e ON m.id_estudiante = e.id_estudiante "
                   + "INNER JOIN curso c ON m.id_curso = c.id_curso "
                   + "ORDER BY m.id_matricula DESC";
        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearMatricula(rs));
            }
        }
        return lista;
    }

    /**
     * Busca matrículas filtrando por nombre de estudiante, curso o estado.
     */
    public List<Matricula> buscarMatricula(String valor) throws SQLException {
        List<Matricula> lista = new ArrayList<>();
        String sql = "SELECT m.id_matricula, m.id_estudiante, m.id_curso, m.estado, m.observacion, m.fecha_matricula, "
                   + "CONCAT(e.nombre, ' ', e.apellido) AS nombre_estudiante, "
                   + "c.nombre_curso AS nombre_curso "
                   + "FROM matricula m "
                   + "INNER JOIN estudiante e ON m.id_estudiante = e.id_estudiante "
                   + "INNER JOIN curso c ON m.id_curso = c.id_curso "
                   + "WHERE CONCAT(e.nombre, ' ', e.apellido) LIKE ? OR c.nombre_curso LIKE ? OR m.estado LIKE ? "
                   + "ORDER BY m.id_matricula DESC";
        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String bus = "%" + (valor != null ? valor.trim() : "") + "%";
            ps.setString(1, bus);
            ps.setString(2, bus);
            ps.setString(3, bus);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearMatricula(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Elimina una matrícula por su identificador.
     */
    public boolean eliminarMatricula(int idMatricula) throws SQLException {
        String sql = "DELETE FROM matricula WHERE id_matricula = ?";
        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idMatricula);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Verifica si ya existe una matrícula para el estudiante en el curso indicado.
     */
    public boolean existeMatricula(int idEstudiante, int idCurso) throws SQLException {
        String sql = "SELECT COUNT(1) FROM matricula WHERE id_estudiante = ? AND id_curso = ?";
        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEstudiante);
            ps.setInt(2, idCurso);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /**
     * Cuenta el total de estudiantes matriculados con estado activo.
     */
    public int contarMatriculasActivas() throws SQLException {
        String sql = "SELECT COUNT(1) FROM matricula WHERE UPPER(estado) IN ('ACTIVO', 'ACTIVA')";
        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Matricula mapearMatricula(ResultSet rs) throws SQLException {
        Matricula matri = new Matricula();
        matri.setIdMatricula(rs.getInt("id_matricula"));
        matri.setIdEstudiante(rs.getInt("id_estudiante"));
        matri.setIdCurso(rs.getInt("id_curso"));
        matri.setEstado(rs.getString("estado"));
        matri.setObservacion(rs.getString("observacion"));
        matri.setFechaMatricula(rs.getTimestamp("fecha_matricula"));
        matri.setNombreEstudiante(rs.getString("nombre_estudiante"));
        matri.setNombreCurso(rs.getString("nombre_curso"));
        return matri;
    }
}
