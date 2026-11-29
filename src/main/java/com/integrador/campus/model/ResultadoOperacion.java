package com.integrador.campus.model;

/** Resultado comun de insertar, actualizar o borrar: mensaje, id generado y filas afectadas. */
public class ResultadoOperacion {

    private String mensaje;
    private Integer idGenerado;       // null si el procedimiento no inserta
    private int filasAfectadas;       // 0 si el procedimiento solo inserta
    private boolean exitoso;

    public String getMensaje() { return mensaje; }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
        this.exitoso = mensaje != null && mensaje.toLowerCase().contains("correctamente");
    }

    public Integer getIdGenerado() { return idGenerado; }
    public void setIdGenerado(Integer idGenerado) { this.idGenerado = idGenerado; }

    public int getFilasAfectadas() { return filasAfectadas; }
    public void setFilasAfectadas(int filasAfectadas) { this.filasAfectadas = filasAfectadas; }

    public boolean isExitoso() { return exitoso; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(exitoso ? "[OK] " : "[RECHAZADO] ").append(mensaje);
        if (idGenerado != null) {
            sb.append(" (id generado: ").append(idGenerado).append(")");
        }
        if (filasAfectadas > 0) {
            sb.append(" (filas afectadas: ").append(filasAfectadas).append(")");
        }
        return sb.toString();
    }
}
