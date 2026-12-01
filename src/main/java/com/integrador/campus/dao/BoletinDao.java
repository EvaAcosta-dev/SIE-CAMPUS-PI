package com.integrador.campus.dao;

import com.integrador.campus.config.BDConnection;
import com.integrador.campus.dao.ProcedimientosAlmacenadosDao.ItemBoletinDetalle;
import com.integrador.campus.dao.ProcedimientosAlmacenadosDao.ResultadoBoletinSP;
import com.integrador.campus.dao.ProcedimientosAlmacenadosDao.ResultadoOperacionSP;
import com.integrador.campus.model.Boletin;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la gestión de boletines académicos.
 * Responsable únicamente del acceso a datos (sin componentes visuales ni JOptionPane).
 */
public class BoletinDao {

    /**
     * Genera un boletín ejecutando el procedimiento almacenado sp_generar_boletin (RF.16).
     */
    public ResultadoBoletinSP generarBoletinSP(int idUsuario, int idRol, Boletin b) throws SQLException {
        String sql = "{CALL sp_generar_boletin(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}";

        try (Connection con = BDConnection.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, idUsuario);
            cs.setInt(2, idRol);
            cs.setInt(3, b.getIdEstudiante());
            cs.setInt(4, b.getIdCurso());
            cs.setInt(5, b.getAnioLectivo());
            cs.setString(6, b.getPeriodo());

            cs.registerOutParameter(7, Types.INTEGER);    // p_id_boletin
            cs.registerOutParameter(8, Types.DECIMAL);    // p_promedio
            cs.registerOutParameter(9, Types.INTEGER);    // p_aprobadas
            cs.registerOutParameter(10, Types.INTEGER);   // p_reprobadas
            cs.registerOutParameter(11, Types.VARCHAR);   // p_estado_academico
            cs.registerOutParameter(12, Types.VARCHAR);   // p_mensaje
            cs.registerOutParameter(13, Types.INTEGER);   // p_estado

            boolean tieneResultSet = cs.execute();

            List<ItemBoletinDetalle> detalle = new ArrayList<>();
            if (tieneResultSet) {
                try (ResultSet rs = cs.getResultSet()) {
                    while (rs != null && rs.next()) {
                        detalle.add(new ItemBoletinDetalle(
                                rs.getString("nombre_materia"),
                                rs.getDouble("nota"),
                                rs.getString("periodo"),
                                rs.getString("observacion")
                        ));
                    }
                }
            }

            int idGenerado = cs.getInt(7);
            Integer idBoletin = cs.wasNull() ? null : idGenerado;
            double promedio = cs.getDouble(8);
            int aprobadas = cs.getInt(9);
            int reprobadas = cs.getInt(10);
            String estadoAcademico = cs.getString(11);
            String mensaje = cs.getString(12);
            int estado = cs.getInt(13);

            if (estado == 1 && idBoletin != null) {
                b.setIdBoletin(idBoletin);
                b.setPromedioGeneral(promedio);
                b.setAprobadas(aprobadas);
                b.setReprobadas(reprobadas);
                b.setEstadoBoletin(estadoAcademico);
            }

            return new ResultadoBoletinSP(
                    estado == 1, mensaje, idBoletin, promedio,
                    aprobadas, reprobadas, estadoAcademico, detalle
            );
        }
    }

    /**
     * Elimina un boletín mediante el procedimiento almacenado sp_eliminar_boletin.
     */
    public ResultadoOperacionSP eliminarBoletinSP(int idBoletin) throws SQLException {
        String sql = "{CALL sp_eliminar_boletin(?, ?, ?, ?)}";

        try (Connection con = BDConnection.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, idBoletin);
            cs.registerOutParameter(2, Types.INTEGER); // p_filas_afectadas
            cs.registerOutParameter(3, Types.VARCHAR); // p_mensaje
            cs.registerOutParameter(4, Types.INTEGER); // p_estado

            cs.execute();

            int filas = cs.getInt(2);
            String mensaje = cs.getString(3);
            int estado = cs.getInt(4);

            return new ResultadoOperacionSP(estado == 1, mensaje, filas);
        }
    }

    /**
     * Consulta los boletines de un estudiante mediante sp_consultar_boletines_estudiante.
     */
    public List<Boletin> listarBoletinesSP(int idEstudiante) throws SQLException {
        List<Boletin> lista = new ArrayList<>();
        String sql = "{CALL sp_consultar_boletines_estudiante(?)}";

        try (Connection con = BDConnection.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idEstudiante);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    Boletin b = new Boletin();
                    b.setIdBoletin(rs.getInt("id_boletin"));
                    b.setIdEstudiante(rs.getInt("id_estudiante"));
                    b.setNombreEstudiante(rs.getString("nombre_estudiante"));
                    b.setNombreCurso(rs.getString("nombre_curso"));
                    b.setAnioLectivo(rs.getInt("anio_lectivo"));
                    b.setPeriodo(rs.getString("periodo"));
                    b.setPromedioGeneral(rs.getDouble("promedio_general"));
                    b.setAprobadas(rs.getInt("aprobadas"));
                    b.setReprobadas(rs.getInt("reprobadas"));
                    b.setEstadoBoletin(rs.getString("estado_boletin"));
                    b.setFechaGeneracion(rs.getTimestamp("fecha_generacion"));
                    lista.add(b);
                }
            }
        }
        return lista;
    }

    /**
     * Inserta un boletín directamente en la tabla boletin.
     */
    public boolean generarBoletin(Boletin b) throws SQLException {
        String sql = "INSERT INTO boletin (id_estudiante, id_curso, anio_lectivo, periodo, promedio_general, aprobadas, reprobadas, estado_boletin) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, b.getIdEstudiante());
            ps.setInt(2, b.getIdCurso());
            ps.setInt(3, b.getAnioLectivo());
            ps.setString(4, b.getPeriodo());
            ps.setDouble(5, b.getPromedioGeneral());
            ps.setInt(6, b.getAprobadas());
            ps.setInt(7, b.getReprobadas());
            ps.setString(8, b.getEstadoBoletin());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Lista los boletines de un estudiante específico.
     */
    public List<Boletin> listarBoletines(int idEstudiante) throws SQLException {
        List<Boletin> lista = new ArrayList<>();
        String sql = "SELECT b.id_boletin, b.id_estudiante, b.id_curso, b.anio_lectivo, b.periodo, "
                   + "b.promedio_general, b.aprobadas, b.reprobadas, b.estado_boletin, b.fecha_generacion, "
                   + "CONCAT(e.nombre, ' ', e.apellido) AS nombre_estudiante, "
                   + "co.nombre_curso AS nombre_curso "
                   + "FROM boletin b "
                   + "INNER JOIN estudiante e ON b.id_estudiante = e.id_estudiante "
                   + "INNER JOIN curso co ON b.id_curso = co.id_curso "
                   + "WHERE b.id_estudiante = ? "
                   + "ORDER BY b.anio_lectivo DESC, b.periodo";
        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEstudiante);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearBoletin(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Lista todos los boletines con filtro opcional por estudiante, curso, periodo o estado.
     */
    public List<Boletin> listarTodosBoletines(String filtro) throws SQLException {
        List<Boletin> lista = new ArrayList<>();
        boolean tieneFiltro = filtro != null && !filtro.trim().isEmpty();
        String sql = "SELECT b.id_boletin, b.id_estudiante, b.id_curso, b.anio_lectivo, b.periodo, "
                   + "b.promedio_general, b.aprobadas, b.reprobadas, b.estado_boletin, b.fecha_generacion, "
                   + "CONCAT(e.nombre, ' ', e.apellido) AS nombre_estudiante, "
                   + "co.nombre_curso AS nombre_curso "
                   + "FROM boletin b "
                   + "INNER JOIN estudiante e ON b.id_estudiante = e.id_estudiante "
                   + "INNER JOIN curso co ON b.id_curso = co.id_curso ";
        if (tieneFiltro) {
            sql += "WHERE CONCAT(e.nombre, ' ', e.apellido) LIKE ? "
                 + "OR co.nombre_curso LIKE ? OR b.periodo LIKE ? OR b.estado_boletin LIKE ? ";
        }
        sql += "ORDER BY b.id_boletin DESC";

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
                    lista.add(mapearBoletin(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Lista boletines aplicando reglas de visibilidad por rol:
     * - ESTUDIANTE: solo sus propios boletines.
     * - PADRE: boletines de sus hijos vinculados.
     * - DOCENTE: boletines de estudiantes en sus cursos asignados.
     * - ADMIN / REGISTRO ACADEMICO: acceso completo.
     */
    public List<Boletin> listarBoletinesPorRol(
            String rol, int idUsuario, Integer idEstudiante, String filtro) throws SQLException {

        List<Boletin> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT b.id_boletin, b.id_estudiante, b.id_curso, b.anio_lectivo, b.periodo, ")
           .append("b.promedio_general, b.aprobadas, b.reprobadas, b.estado_boletin, b.fecha_generacion, ")
           .append("CONCAT(e.nombre, ' ', e.apellido) AS nombre_estudiante, ")
           .append("co.nombre_curso AS nombre_curso ")
           .append("FROM boletin b ")
           .append("INNER JOIN estudiante e ON b.id_estudiante = e.id_estudiante ")
           .append("INNER JOIN curso co ON b.id_curso = co.id_curso ")
           .append("WHERE 1=1 ");

        String rolNorm = rol != null ? rol.trim().toUpperCase() : "";
        if ("ESTUDIANTE".equals(rolNorm)) {
            sql.append("AND e.id_usuario = ? ");
        } else if ("PADRE".equals(rolNorm)) {
            sql.append("AND b.id_estudiante IN (")
               .append("SELECT r.id_estudiante FROM rel_padre_estudiante r ")
               .append("INNER JOIN padre p ON p.id_padre = r.id_padre WHERE p.id_usuario = ?) ");
        } else if ("DOCENTE".equals(rolNorm)) {
            sql.append("AND EXISTS (SELECT 1 FROM asignacion_docente ad ")
               .append("INNER JOIN docente d ON d.id_docente = ad.id_docente ")
               .append("WHERE d.id_usuario = ? AND ad.id_curso = b.id_curso AND UPPER(ad.estado) = 'ACTIVA') ");
        }

        if (idEstudiante != null && idEstudiante > 0) {
            sql.append("AND b.id_estudiante = ? ");
        }
        if (filtro != null && !filtro.trim().isEmpty()) {
            sql.append("AND (CONCAT(e.nombre, ' ', e.apellido) LIKE ? OR co.nombre_curso LIKE ? OR b.periodo LIKE ? OR b.estado_boletin LIKE ?) ");
        }
        sql.append("ORDER BY b.anio_lectivo DESC, b.periodo ASC");

        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            int idx = 1;
            if ("ESTUDIANTE".equals(rolNorm) || "PADRE".equals(rolNorm) || "DOCENTE".equals(rolNorm)) {
                ps.setInt(idx++, idUsuario);
            }
            if (idEstudiante != null && idEstudiante > 0) {
                ps.setInt(idx++, idEstudiante);
            }
            if (filtro != null && !filtro.trim().isEmpty()) {
                String bus = "%" + filtro.trim() + "%";
                for (int i = 0; i < 4; i++) {
                    ps.setString(idx++, bus);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearBoletin(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Actualiza el estado de un boletín existente.
     */
    public boolean actualizarEstadoBoletin(int idBoletin, String estado) throws SQLException {
        String sql = "UPDATE boletin SET estado_boletin = ? WHERE id_boletin = ?";
        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estado);
            ps.setInt(2, idBoletin);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Elimina un boletín por su identificador.
     */
    public boolean eliminarBoletin(int idBoletin) throws SQLException {
        String sql = "DELETE FROM boletin WHERE id_boletin = ?";
        try (Connection con = BDConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idBoletin);
            return ps.executeUpdate() > 0;
        }
    }

    private Boletin mapearBoletin(ResultSet rs) throws SQLException {
        Boletin b = new Boletin();
        b.setIdBoletin(rs.getInt("id_boletin"));
        b.setIdEstudiante(rs.getInt("id_estudiante"));
        b.setIdCurso(rs.getInt("id_curso"));
        b.setAnioLectivo(rs.getInt("anio_lectivo"));
        b.setPeriodo(rs.getString("periodo"));
        b.setPromedioGeneral(rs.getDouble("promedio_general"));
        b.setAprobadas(rs.getInt("aprobadas"));
        b.setReprobadas(rs.getInt("reprobadas"));
        b.setEstadoBoletin(rs.getString("estado_boletin"));
        b.setFechaGeneracion(rs.getTimestamp("fecha_generacion"));
        b.setNombreEstudiante(rs.getString("nombre_estudiante"));
        b.setNombreCurso(rs.getString("nombre_curso"));
        return b;
    }
}
