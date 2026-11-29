package com.integrador.campus;

import com.integrador.campus.config.BDConnection;
import com.integrador.campus.dao.ProcedimientoDao;
import com.integrador.campus.model.BoletinConsolidado;
import com.integrador.campus.model.ItemBoletin;
import com.integrador.campus.model.ResultadoOperacion;

import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Pruebas de los cinco procedimientos almacenados llamados desde Java.
 *
 * <p>Ejecucion:
 * {@code mvn exec:java -Dexec.mainClass=com.integrador.campus.PruebaProcedimientos}</p>
 *
 * <p>Crea sus propios datos de apoyo y borra al terminar solo lo que creo, de
 * modo que la corrida es repetible y la base queda como estaba.</p>
 */
public class PruebaProcedimientos {

    private static int pruebas = 0;
    private static int fallos = 0;

    private static int idEstudiante = 0;
    private static int idCalificacionPrueba = 0;

    private static final int ANIO = 2026;

    /** Datos de la corrida. Lo que ya existia se reutiliza y no se borra al final. */
    private static int idAnio, idPeriodo, idUsuarioDocente, idDocente, idCurso, idMate, idCien;
    private static boolean creoAnio, creoPeriodo, creoUsuarioDocente, creoDocente, creoCurso;

    public static void main(String[] args) {
        ProcedimientoDao dao = new ProcedimientoDao();

        separador("PRUEBAS DE PROCEDIMIENTOS ALMACENADOS - SISTEMA CAMPUS");
        System.out.println("Clase usada en Java: java.sql.CallableStatement");
        System.out.println("Conexion: BDConnection (config.properties)");

        try {
            borrarEstudiantesDePrueba();
            prepararDatosDePrueba();
            System.out.println("\n[Info] Datos de prueba listos; la corrida empieza limpia.");

            pruebaInsertarMatricula(dao);
            pruebaInsertarCalificacion(dao);
            pruebaActualizarCalificacion(dao);
            pruebaConsultarBoletin(dao);
            pruebaEliminarCalificacion(dao);
        } catch (SQLException e) {
            // Una excepcion que aborta la corrida tambien es un fallo: si no, el
            // resumen diria "TODAS PASARON" sin haber corrido todos los casos.
            pruebas++;
            fallos++;
            System.out.println();
            System.out.println("  [FALLA] Excepcion SQL que aborto las pruebas restantes:");
            System.out.println("  " + e.getMessage());
        } finally {
            borrarDatosDePrueba();
        }

        separador("RESUMEN");
        System.out.println("Pruebas ejecutadas: " + pruebas);
        System.out.println("Pruebas con resultado inesperado: " + fallos);
        System.out.println(fallos == 0
                ? "TODAS LAS PRUEBAS PASARON"
                : "HAY " + fallos + " PRUEBA(S) QUE REVISAR");
    }

    // ---------------------------------------------------------------
    // Preparacion y limpieza de datos
    // ---------------------------------------------------------------

    /** Borra los estudiantes que dejan las corridas anteriores de esta suite. */
    private static void borrarEstudiantesDePrueba() throws SQLException {
        String[] sentencias = {
            "DELETE FROM calificacion WHERE id_estudiante IN "
                + "(SELECT id_estudiante FROM estudiante WHERE num_documento LIKE '1002003%')",
            "DELETE FROM boletin WHERE id_estudiante IN "
                + "(SELECT id_estudiante FROM estudiante WHERE num_documento LIKE '1002003%')",
            "DELETE FROM matricula WHERE id_estudiante IN "
                + "(SELECT id_estudiante FROM estudiante WHERE num_documento LIKE '1002003%')",
            "DELETE FROM estudiante WHERE num_documento LIKE '1002003%'",
            "DELETE FROM usuario WHERE Correo IN "
                + "('ana.gomez@campus.com','pedro.lopez@campus.com',"
                + "'luis.rojas@campus.com','sin.nombre@campus.com')"
        };

        try (Connection con = BDConnection.getConnection();
             Statement st = con.createStatement()) {
            for (String sql : sentencias) {
                st.executeUpdate(sql);
            }
        }
    }

    /** Crea lo minimo para probar, reutilizando lo que ya exista. */
    private static void prepararDatosDePrueba() throws SQLException {
        try (Connection con = BDConnection.getConnection();
             Statement st = con.createStatement()) {

            idAnio = entero(con, "SELECT id_anio FROM anio_lectivo WHERE anio = " + ANIO);
            if (idAnio == 0) {
                st.executeUpdate("INSERT INTO anio_lectivo (anio, fecha_inicio, fecha_fin, estado) "
                        + "VALUES (" + ANIO + ", '" + ANIO + "-01-15', '" + ANIO + "-11-30', 'ACTIVO')",
                        Statement.RETURN_GENERATED_KEYS);
                idAnio = ultimoId(st);
                creoAnio = true;
            }

            idPeriodo = entero(con, "SELECT id_periodo FROM periodos WHERE id_anio = " + idAnio
                    + " AND orden = 1");
            if (idPeriodo == 0) {
                st.executeUpdate("INSERT INTO periodos (nombre_periodo, id_anio, orden, fecha_inicio, fecha_fin, activo) "
                        + "VALUES ('PERIODO 1', " + idAnio + ", 1, '" + ANIO + "-01-01', '"
                        + ANIO + "-12-31', 1)", Statement.RETURN_GENERATED_KEYS);
                idPeriodo = ultimoId(st);
                creoPeriodo = true;
            }

            idUsuarioDocente = entero(con, "SELECT id_usuario FROM usuario WHERE Correo = 'docente@campus.com'");
            if (idUsuarioDocente == 0) {
                st.executeUpdate("INSERT INTO usuario (Nombre, Apellido, Correo, Contrasena, id_rol, activo) "
                        + "VALUES ('Carlos', 'Ramirez', 'docente@campus.com', '$1234', "
                        + "(SELECT id_rol FROM rol WHERE nombre_rol = 'DOCENTE'), 1)",
                        Statement.RETURN_GENERATED_KEYS);
                idUsuarioDocente = ultimoId(st);
                creoUsuarioDocente = true;
            }

            idDocente = entero(con, "SELECT id_docente FROM docente WHERE documento = '90012345'");
            if (idDocente == 0) {
                st.executeUpdate("INSERT INTO docente (id_usuario, nombre, apellido, documento, correo) "
                        + "VALUES (" + idUsuarioDocente + ", 'Carlos', 'Ramirez', '90012345', 'docente@campus.com')",
                        Statement.RETURN_GENERATED_KEYS);
                idDocente = ultimoId(st);
                creoDocente = true;
            }

            idCurso = entero(con, "SELECT id_curso FROM curso WHERE nombre_curso = '6-1'");
            if (idCurso == 0) {
                st.executeUpdate("INSERT INTO curso (nombre_curso, id_grado, id_anio, id_docente_director, id_jornada) "
                        + "SELECT '6-1', (SELECT MIN(id_grado) FROM grado), "
                        + idAnio + ", " + idDocente + ", (SELECT MIN(id_jornada) FROM jornada)",
                        Statement.RETURN_GENERATED_KEYS);
                idCurso = ultimoId(st);
                creoCurso = true;
            }

            idMate = idDeMateria(con, st, "Matematicas");
            idCien = idDeMateria(con, st, "Ciencias Naturales");

            asignar(con, st, idMate);
            asignar(con, st, idCien);
        }
    }

    private static int idDeMateria(Connection con, Statement st, String nombre) throws SQLException {
        int id = entero(con, "SELECT id_materia FROM materia WHERE nombre_materia = '" + nombre + "'");
        if (id == 0) {
            st.executeUpdate("INSERT INTO materia (nombre_materia) VALUES ('" + nombre + "')",
                    Statement.RETURN_GENERATED_KEYS);
            id = ultimoId(st);
        }
        return id;
    }

    private static void asignar(Connection con, Statement st, int idMateria) throws SQLException {
        if (entero(con, "SELECT id_asignacion FROM asignacion_docente WHERE id_docente = "
                + idDocente + " AND id_materia = " + idMateria + " AND id_curso = " + idCurso) == 0) {
            st.executeUpdate("INSERT INTO asignacion_docente (id_docente, id_materia, id_curso, anio_lectivo, estado) "
                    + "VALUES (" + idDocente + ", " + idMateria + ", " + idCurso + ", " + ANIO + ", 'ACTIVA')");
        }
    }

    /** Borra los datos de la corrida. Solo elimina los catalogos que la suite creo. */
    private static void borrarDatosDePrueba() {        try (Connection con = BDConnection.getConnection();
             Statement st = con.createStatement()) {

            borrarEstudiantesDePrueba();

            if (creoCurso) {
                st.executeUpdate("DELETE FROM asignacion_docente WHERE id_curso = " + idCurso);
                st.executeUpdate("DELETE FROM curso WHERE id_curso = " + idCurso);
            }
            if (creoDocente) {
                st.executeUpdate("DELETE FROM docente WHERE id_docente = " + idDocente);
            }
            if (creoUsuarioDocente) {
                st.executeUpdate("DELETE FROM usuario WHERE id_usuario = " + idUsuarioDocente);
            }
            if (creoPeriodo) {
                st.executeUpdate("DELETE FROM periodos WHERE id_periodo = " + idPeriodo);
            }
            if (creoAnio) {
                st.executeUpdate("DELETE FROM anio_lectivo WHERE id_anio = " + idAnio);
            }
        } catch (SQLException e) {
            System.out.println("\n[Info] No se pudieron borrar todos los datos de prueba: " + e.getMessage());
        }
    }

    private static int entero(Connection con, String sql) throws SQLException {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private static int ultimoId(Statement st) throws SQLException {
        try (ResultSet rs = st.getGeneratedKeys()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // ---------------------------------------------------------------
    // 1. INSERTAR - matricula de estudiante
    // ---------------------------------------------------------------
    private static void pruebaInsertarMatricula(ProcedimientoDao dao) throws SQLException {
        separador("1. INSERTAR - sp_registrar_matricula_estudiante (RF.10)");

        System.out.println("\n>> Caso 1.1  Datos validos (debe registrar la matricula)");
        ResultadoOperacion r1 = dao.registrarMatriculaEstudiante(
                "Ana", "Gomez", "ana.gomez@campus.com", "$1234",
                "1002003001", Date.valueOf("2012-05-14"), "3001112233",
                idCurso, ANIO);
        imprimir(r1);
        comprobar(r1.isExitoso() && r1.getIdGenerado() != null,
                "debia insertar y devolver el id del estudiante");

        idEstudiante = r1.getIdGenerado() == null ? 0 : r1.getIdGenerado();

        System.out.println("\n>> Caso 1.2  Correo duplicado (debe rechazar, regla E3)");
        ResultadoOperacion r2 = dao.registrarMatriculaEstudiante(
                "Pedro", "Lopez", "ana.gomez@campus.com", "$1234",
                "1002003002", Date.valueOf("2011-03-08"), "3004445566",
                idCurso, ANIO);
        imprimir(r2);
        comprobar(!r2.isExitoso(), "debia rechazar por correo ya registrado");

        System.out.println("\n>> Caso 1.3  Documento duplicado (debe rechazar, regla E4)");
        ResultadoOperacion r3 = dao.registrarMatriculaEstudiante(
                "Pedro", "Lopez", "pedro.lopez@campus.com", "$1234",
                "1002003001", Date.valueOf("2011-03-08"), "3004445566",
                idCurso, ANIO);
        imprimir(r3);
        comprobar(!r3.isExitoso(), "debia rechazar por documento ya registrado");

        System.out.println("\n>> Caso 1.4  Curso inexistente (debe rechazar, regla E5)");
        ResultadoOperacion r4 = dao.registrarMatriculaEstudiante(
                "Luis", "Rojas", "luis.rojas@campus.com", "$1234",
                "1002003003", Date.valueOf("2012-01-20"), "3007778899",
                99999, ANIO);
        imprimir(r4);
        comprobar(!r4.isExitoso(), "debia rechazar por curso inexistente");

        System.out.println("\n>> Caso 1.5  Campo obligatorio vacio (debe rechazar, regla E1)");
        ResultadoOperacion r5 = dao.registrarMatriculaEstudiante(
                "", "Rojas", "sin.nombre@campus.com", "$1234",
                "1002003004", Date.valueOf("2012-01-20"), "3007778899",
                idCurso, ANIO);
        imprimir(r5);
        comprobar(!r5.isExitoso(), "debia rechazar por nombre vacio");

        System.out.println("\n[Info] Estudiante de prueba creado con id = " + idEstudiante);
    }

    // ---------------------------------------------------------------
    // 2. INSERTAR - calificacion
    // ---------------------------------------------------------------
    private static void pruebaInsertarCalificacion(ProcedimientoDao dao) throws SQLException {
        separador("2. INSERTAR - sp_registrar_calificacion (RF.12)");

        System.out.println("\n>> Caso 2.1  Nota valida de Matematicas (debe registrar)");
        ResultadoOperacion c1 = dao.registrarCalificacion(
                idUsuarioDocente, idEstudiante, idMate, 4.50, Date.valueOf("2026-04-20"));
        imprimir(c1);
        comprobar(c1.isExitoso(), "debia registrar la calificacion");
        idCalificacionPrueba = c1.getIdGenerado() == null ? 0 : c1.getIdGenerado();

        System.out.println("\n>> Caso 2.2  Nota fuera de rango 6.0 (debe rechazar, regla E2)");
        ResultadoOperacion c2 = dao.registrarCalificacion(
                idUsuarioDocente, idEstudiante, idCien, 6.00, Date.valueOf("2026-04-21"));
        imprimir(c2);
        comprobar(!c2.isExitoso(), "debia rechazar por nota mayor a 5.0");

        System.out.println("\n>> Caso 2.3  Nota valida de Ciencias (debe registrar)");
        ResultadoOperacion c3 = dao.registrarCalificacion(
                idUsuarioDocente, idEstudiante, idCien, 3.20, Date.valueOf("2026-04-22"));
        imprimir(c3);
        comprobar(c3.isExitoso(), "debia registrar la segunda calificacion");

        System.out.println("\n>> Caso 2.4  Materia no asignada al docente (debe rechazar, regla E4)");
        ResultadoOperacion c4 = dao.registrarCalificacion(
                idUsuarioDocente, idEstudiante, 99, 4.00, Date.valueOf("2026-04-23"));
        imprimir(c4);
        comprobar(!c4.isExitoso(), "debia rechazar por materia no asignada");
    }

    // ---------------------------------------------------------------
    // 3. ACTUALIZAR - calificacion
    // ---------------------------------------------------------------
    private static void pruebaActualizarCalificacion(ProcedimientoDao dao) throws SQLException {
        separador("3. ACTUALIZAR - sp_actualizar_calificacion");

        System.out.println("\n>> Caso 3.1  Cambiar la nota a 2.80 (debe actualizar 1 fila)");
        ResultadoOperacion a1 = dao.actualizarCalificacion(
                idCalificacionPrueba, 2.80, "Corregida tras revision del docente");
        imprimir(a1);
        comprobar(a1.isExitoso() && a1.getFilasAfectadas() == 1,
                "debia actualizar exactamente 1 fila");

        System.out.println("\n>> Caso 3.2  Nota invalida 7.0 (debe rechazar, regla E2)");
        ResultadoOperacion a2 = dao.actualizarCalificacion(
                idCalificacionPrueba, 7.00, "Nota imposible");
        imprimir(a2);
        comprobar(!a2.isExitoso(), "debia rechazar por nota fuera de rango");

        System.out.println("\n>> Caso 3.3  Calificacion inexistente (debe rechazar)");
        ResultadoOperacion a3 = dao.actualizarCalificacion(999999, 4.00, "no existe");
        imprimir(a3);
        comprobar(!a3.isExitoso(), "debia rechazar por calificacion inexistente");
    }

    // ---------------------------------------------------------------
    // 4. CONSULTAR - boletin
    // ---------------------------------------------------------------
    private static void pruebaConsultarBoletin(ProcedimientoDao dao) throws SQLException {
        separador("4. CONSULTAR - sp_generar_boletin (RF.16)");

        // 1 = admin@campus.com (semilla de escuela_usuario.sql) y rol ADMIN.
        int idUsuarioAdmin = 1;
        int idRolAdmin     = 1;

        System.out.println("\n>> Caso 4.1  Administrador consulta el boletin (debe autorizar)");
        BoletinConsolidado b1 = dao.generarBoletin(idUsuarioAdmin, idRolAdmin, idEstudiante, ANIO);
        imprimirBoletin(b1);
        comprobar(b1.isExitoso(), "el administrador debia tener acceso");
        comprobar(!b1.getItems().isEmpty(), "debia devolver las notas por materia");

        System.out.println("\n>> Caso 4.2  Docente del curso consulta (debe autorizar por asignacion)");
        BoletinConsolidado b2 = dao.generarBoletin(idUsuarioDocente, 2, idEstudiante, ANIO);
        System.out.println("  " + b2.getMensaje());
        comprobar(b2.isExitoso(), "el docente con asignacion en el curso debia tener acceso");

        System.out.println("\n>> Caso 4.3  Rol no autorizado - 99 (debe rechazar, regla E3)");
        BoletinConsolidado b3 = dao.generarBoletin(idUsuarioAdmin, 99, idEstudiante, ANIO);
        System.out.println("  " + b3.getMensaje());
        comprobar(!b3.isExitoso(), "debia rechazar un rol inexistente");

        System.out.println("\n>> Caso 4.4  Anio sin calificaciones (debe rechazar, regla E5)");
        BoletinConsolidado b4 = dao.generarBoletin(idUsuarioAdmin, idRolAdmin, idEstudiante, ANIO - 1);
        System.out.println("  " + b4.getMensaje());
        comprobar(!b4.isExitoso(), "debia rechazar por no haber calificaciones");
    }

    // ---------------------------------------------------------------
    // 5. BORRAR - calificacion
    // ---------------------------------------------------------------
    private static void pruebaEliminarCalificacion(ProcedimientoDao dao) throws SQLException {
        separador("5. BORRAR - sp_eliminar_calificacion");

        System.out.println("\n>> Caso 5.1  Eliminar la calificacion de prueba (debe borrar 1 fila)");
        ResultadoOperacion d1 = dao.eliminarCalificacion(idCalificacionPrueba);
        imprimir(d1);
        comprobar(d1.isExitoso() && d1.getFilasAfectadas() == 1,
                "debia borrar exactamente 1 fila");

        System.out.println("\n>> Caso 5.2  Eliminar la misma dos veces (debe rechazar)");
        ResultadoOperacion d2 = dao.eliminarCalificacion(idCalificacionPrueba);
        imprimir(d2);
        comprobar(!d2.isExitoso(), "debia rechazar por calificacion ya inexistente");
    }

    // ---------------------------------------------------------------
    // Utilidades
    // ---------------------------------------------------------------
    private static void imprimir(ResultadoOperacion r) {
        System.out.println("  " + r);
    }

    private static void imprimirBoletin(BoletinConsolidado b) {
        if (!b.isExitoso()) {
            System.out.println("  [RECHAZADO] " + b.getMensaje());
            return;
        }
        System.out.println("  [OK] " + b.getMensaje());
        System.out.println("  Estudiante : " + b.getNombreEstudiante());
        System.out.println("  Curso      : " + b.getCurso());
        System.out.println("  Promedio   : " + b.getPromedio());
        System.out.println("  Aprobadas  : " + b.getAprobadas());
        System.out.println("  Reprobadas : " + b.getReprobadas());
        System.out.println("  Estado     : " + b.getEstado());
        System.out.println("  Notas por materia:");
        for (ItemBoletin i : b.getItems()) {
            System.out.println(i);
        }
    }

    private static void separador(String titulo) {
        System.out.println();
        System.out.println("=".repeat(70));
        System.out.println(titulo);
        System.out.println("=".repeat(70));
    }

    private static void comprobar(boolean condicion, String descripcion) {
        pruebas++;
        if (condicion) {
            System.out.println("  [PASA] " + descripcion);
        } else {
            fallos++;
            System.out.println("  [FALLA] " + descripcion);
        }
    }
}
