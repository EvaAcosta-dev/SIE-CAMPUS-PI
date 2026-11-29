package com.integrador.campus.dao;

import com.integrador.campus.config.BDConnection;
import com.integrador.campus.model.BoletinConsolidado;
import com.integrador.campus.model.ItemBoletin;
import com.integrador.campus.model.ResultadoOperacion;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

/** Acceso a los procedimientos almacenados mediante {@link CallableStatement}. */
public class ProcedimientoDao {

    /** INSERTAR (RF.10): usuario, estudiante y matricula en una sola transaccion. */
    public ResultadoOperacion registrarMatriculaEstudiante(
            String nombre, String apellido, String correo, String contrasena,
            String numDocumento, Date fechaNacimiento, String telefono,
            int idCurso, int anioLectivo) throws SQLException {

        String sql = "{CALL sp_registrar_matricula_estudiante(?,?,?,?,?,?,?,?,?,?,?)}";

        try (Connection con = BDConnection.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setString(1, nombre);
            cs.setString(2, apellido);
            cs.setString(3, correo);
            cs.setString(4, contrasena);
            cs.setString(5, numDocumento);
            cs.setDate(6, fechaNacimiento);
            cs.setString(7, telefono);
            cs.setInt(8, idCurso);
            cs.setInt(9, anioLectivo);

            cs.registerOutParameter(10, Types.INTEGER);
            cs.registerOutParameter(11, Types.VARCHAR);

            cs.execute();

            // wasNull() va justo despues del getter: se refiere al ultimo valor leido.
            int idGenerado = cs.getInt(10);
            boolean idEsNulo = cs.wasNull();

            ResultadoOperacion r = new ResultadoOperacion();
            r.setMensaje(cs.getString(11));
            r.setIdGenerado(idEsNulo ? null : idGenerado);
            return r;
        }
    }

    /** INSERTAR (RF.12): calificacion validando docente, periodo y rango de nota. */
    public ResultadoOperacion registrarCalificacion(
            int idUsuario, int idEstudiante, int idMateria,
            double nota, Date fechaRegistro) throws SQLException {

        String sql = "{CALL sp_registrar_calificacion(?,?,?,?,?,?,?)}";

        try (Connection con = BDConnection.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, idUsuario);
            cs.setInt(2, idEstudiante);
            cs.setInt(3, idMateria);
            cs.setDouble(4, nota);
            cs.setDate(5, fechaRegistro);

            cs.registerOutParameter(6, Types.INTEGER);
            cs.registerOutParameter(7, Types.VARCHAR);

            cs.execute();

            int idGenerado = cs.getInt(6);
            boolean idEsNulo = cs.wasNull();

            ResultadoOperacion r = new ResultadoOperacion();
            r.setMensaje(cs.getString(7));
            r.setIdGenerado(idEsNulo ? null : idGenerado);
            return r;
        }
    }

    /** ACTUALIZAR: cambia la nota y la observacion de una calificacion. */
    public ResultadoOperacion actualizarCalificacion(
            int idCalificacion, double nota, String observacion) throws SQLException {

        String sql = "{CALL sp_actualizar_calificacion(?,?,?,?,?)}";

        try (Connection con = BDConnection.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, idCalificacion);
            cs.setDouble(2, nota);
            cs.setString(3, observacion);

            cs.registerOutParameter(4, Types.INTEGER);
            cs.registerOutParameter(5, Types.VARCHAR);

            cs.execute();

            ResultadoOperacion r = new ResultadoOperacion();
            r.setFilasAfectadas(cs.getInt(4));
            r.setMensaje(cs.getString(5));
            return r;
        }
    }

    /** BORRAR: elimina una calificacion por su id. */
    public ResultadoOperacion eliminarCalificacion(int idCalificacion) throws SQLException {
        String sql = "{CALL sp_eliminar_calificacion(?,?,?)}";

        try (Connection con = BDConnection.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, idCalificacion);
            cs.registerOutParameter(2, Types.INTEGER);
            cs.registerOutParameter(3, Types.VARCHAR);

            cs.execute();

            ResultadoOperacion r = new ResultadoOperacion();
            r.setFilasAfectadas(cs.getInt(2));
            r.setMensaje(cs.getString(3));
            return r;
        }
    }

    /**
     * CONSULTAR (RF.16): boletin de un estudiante.
     *
     * <p>Unico procedimiento que devuelve filas y parametros OUT a la vez: hay que
     * agotar el ResultSet antes de leer las salidas, o Connector/J lanza excepcion.</p>
     */
    public BoletinConsolidado generarBoletin(
            int idUsuario, int idRol, int idEstudiante, int anioLectivo) throws SQLException {

        String sql = "{CALL sp_generar_boletin(?,?,?,?,?,?,?,?,?,?,?)}";

        try (Connection con = BDConnection.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, idUsuario);
            cs.setInt(2, idRol);
            cs.setInt(3, idEstudiante);
            cs.setInt(4, anioLectivo);

            cs.registerOutParameter(5,  Types.VARCHAR);   // nombre estudiante
            cs.registerOutParameter(6,  Types.VARCHAR);   // curso
            cs.registerOutParameter(7,  Types.DECIMAL);   // promedio
            cs.registerOutParameter(8,  Types.INTEGER);   // aprobadas
            cs.registerOutParameter(9,  Types.INTEGER);   // reprobadas
            cs.registerOutParameter(10, Types.VARCHAR);   // estado
            cs.registerOutParameter(11, Types.VARCHAR);   // mensaje

            cs.execute();

            BoletinConsolidado b = new BoletinConsolidado();

            try (ResultSet rs = cs.getResultSet()) {
                while (rs != null && rs.next()) {
                    ItemBoletin item = new ItemBoletin();
                    item.setMateria(rs.getString("materia"));
                    item.setPeriodo(rs.getString("periodo"));
                    item.setNota(rs.getDouble("nota"));
                    item.setEstadoMateria(rs.getString("estado_materia"));
                    b.getItems().add(item);
                }
            }

            while (cs.getMoreResults() || cs.getUpdateCount() != -1) {
                // agotar los resultados antes de leer las salidas
            }

            b.setNombreEstudiante(cs.getString(5));
            b.setCurso(cs.getString(6));
            b.setPromedio(cs.getBigDecimal(7));
            b.setAprobadas(cs.getInt(8));
            b.setReprobadas(cs.getInt(9));
            b.setEstado(cs.getString(10));
            b.setMensaje(cs.getString(11));
            return b;
        }
    }
}
