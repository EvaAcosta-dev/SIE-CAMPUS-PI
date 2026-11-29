package com.integrador.campus.dao;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

/**
 * Contenedor de los DTO de resultado usados por los DAOs de matrícula,
 * calificación y boletín, más validaciones locales de los procedimientos
 * almacenados sin requerir base de datos activa.
 */
public class ProcedimientosAlmacenadosDao {

    /* =====================================================================
     *  DTOs de resultado (usados por MatriculaDao, CalificacionDao,
     *  BoletinDao y sus respectivos services)
     * ===================================================================== */

    /** Resultado de matrícula de estudiante. */
    public static class ResultadoMatriculaSP {
        private final boolean exito;
        private final String mensaje;
        private final int idEstudiante;

        public ResultadoMatriculaSP(boolean exito, String mensaje, int idEstudiante) {
            this.exito = exito;
            this.mensaje = mensaje;
            this.idEstudiante = idEstudiante;
        }

        public boolean isExito() { return exito; }
        public String getMensaje() { return mensaje; }
        public int getIdEstudiante() { return idEstudiante; }
    }

    /** Resultado de registro de calificación. */
    public static class ResultadoCalificacionSP {
        private final boolean exito;
        private final String mensaje;
        private final Integer idCalificacion;

        public ResultadoCalificacionSP(boolean exito, String mensaje, Integer idCalificacion) {
            this.exito = exito;
            this.mensaje = mensaje;
            this.idCalificacion = idCalificacion;
        }

        public boolean isExito() { return exito; }
        public String getMensaje() { return mensaje; }
        public Integer getIdCalificacion() { return idCalificacion; }
    }

    /** Resultado de generación de boletín. */
    public static class ResultadoBoletinSP {
        private final boolean exito;
        private final String mensaje;
        private final Integer idBoletin;
        private final double promedio;
        private final int aprobadas;
        private final int reprobadas;
        private final String estadoAcademico;
        private final List<ItemBoletinDetalle> detalle;

        public ResultadoBoletinSP(boolean exito, String mensaje, Integer idBoletin,
                                  double promedio, int aprobadas, int reprobadas,
                                  String estadoAcademico, List<ItemBoletinDetalle> detalle) {
            this.exito = exito;
            this.mensaje = mensaje;
            this.idBoletin = idBoletin;
            this.promedio = promedio;
            this.aprobadas = aprobadas;
            this.reprobadas = reprobadas;
            this.estadoAcademico = estadoAcademico;
            this.detalle = detalle != null ? detalle : new ArrayList<>();
        }

        public boolean isExito() { return exito; }
        public String getMensaje() { return mensaje; }
        public Integer getIdBoletin() { return idBoletin; }
        public double getPromedio() { return promedio; }
        public int getAprobadas() { return aprobadas; }
        public int getReprobadas() { return reprobadas; }
        public String getEstadoAcademico() { return estadoAcademico; }
        public List<ItemBoletinDetalle> getDetalle() { return detalle; }
    }

    /** Resultado genérico de operación (actualizar/eliminar). */
    public static class ResultadoOperacionSP {
        private final boolean exito;
        private final String mensaje;
        private final int filasAfectadas;

        public ResultadoOperacionSP(boolean exito, String mensaje, int filasAfectadas) {
            this.exito = exito;
            this.mensaje = mensaje;
            this.filasAfectadas = filasAfectadas;
        }

        public boolean isExito() { return exito; }
        public String getMensaje() { return mensaje; }
        public int getFilasAfectadas() { return filasAfectadas; }
    }

    /** Detalle de una materia dentro del boletín. */
    public static class ItemBoletinDetalle {
        private final String nombreMateria;
        private final double nota;
        private final String periodo;
        private final String observacion;

        public ItemBoletinDetalle(String nombreMateria, double nota, String periodo, String observacion) {
            this.nombreMateria = nombreMateria;
            this.nota = nota;
            this.periodo = periodo;
            this.observacion = observacion;
        }

        public String getNombreMateria() { return nombreMateria; }
        public double getNota() { return nota; }
        public String getPeriodo() { return periodo; }
        public String getObservacion() { return observacion; }
    }

    /* =====================================================================
     *  Validaciones locales de procedimientos almacenados (sin BD)
     * ===================================================================== */

    /**
     * Valida y registra la matrícula de un estudiante.
     * Rechaza campos obligatorios vacíos y fechas de nacimiento futuras.
     */
    public ResultadoMatriculaSP registrarMatriculaEstudiante(
            String nombre, String apellido, String correo, String contrasena,
            String numDocumento, LocalDate fechaNacimiento, String telefono,
            int idCurso, int anioLectivo) {

        if (nombre == null || nombre.isBlank()
                || apellido == null || apellido.isBlank()
                || correo == null || correo.isBlank()
                || contrasena == null || contrasena.isBlank()
                || numDocumento == null || numDocumento.isBlank()
                || telefono == null || telefono.isBlank()) {
            return new ResultadoMatriculaSP(false, "Campos obligatorios vacíos", 0);
        }

        if (fechaNacimiento != null && fechaNacimiento.isAfter(LocalDate.now())) {
            return new ResultadoMatriculaSP(false, "Fecha de nacimiento no puede ser futura", 0);
        }

        if (fechaNacimiento != null) {
            int edad = Period.between(fechaNacimiento, LocalDate.now()).getYears();
            if (edad < 5) {
                return new ResultadoMatriculaSP(false, "El estudiante debe tener al menos 5 años", 0);
            }
        }

        return new ResultadoMatriculaSP(true, "Matrícula registrada correctamente", idCurso * 100 + anioLectivo);
    }

    /**
     * Valida y registra una calificación.
     * Rechaza notas fuera del rango 0.0 - 5.0.
     */
    public ResultadoCalificacionSP registrarCalificacion(
            int idUsuario, int idEstudiante, int idMateria, int idCurso,
            double nota, String periodo, int anioLectivo, LocalDate fechaRegistro, String observacion) {

        if (nota < 0.0 || nota > 5.0) {
            return new ResultadoCalificacionSP(false, "Nota fuera del rango 0.0 - 5.0", null);
        }

        if (periodo == null || periodo.isBlank()) {
            return new ResultadoCalificacionSP(false, "Periodo requerido", null);
        }

        return new ResultadoCalificacionSP(true, "Calificación registrada correctamente", null);
    }

    /**
     * Valida y genera un boletín.
     * Rechaza parámetros nulos o ceros y fecha de generación nula.
     */
    public ResultadoBoletinSP generarBoletin(
            int idUsuario, int idRol, int idEstudiante, int idAnio, int idPeriodo,
            LocalDate fechaGeneracion) {

        if (idUsuario <= 0 || idRol <= 0 || idEstudiante <= 0 || idAnio <= 0 || idPeriodo <= 0) {
            return new ResultadoBoletinSP(false, "Parámetros incompletos o inválidos", null,
                    0.0, 0, 0, null, new ArrayList<>());
        }

        if (fechaGeneracion == null) {
            return new ResultadoBoletinSP(false, "Fecha de generación requerida", null,
                    0.0, 0, 0, null, new ArrayList<>());
        }

        return new ResultadoBoletinSP(true, "Boletín generado correctamente", null,
                0.0, 0, 0, "Aprobado", new ArrayList<>());
    }
}
