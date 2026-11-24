package com.integrador.campus.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Resultado de sp_generar_boletin: datos del estudiante, consolidado y notas por materia. */
public class BoletinConsolidado {

    private String nombreEstudiante;
    private String curso;
    private BigDecimal promedio;
    private int aprobadas;
    private int reprobadas;
    private String estado;          // APROBADO / REPROBADO
    private String mensaje;
    private final List<ItemBoletin> items = new ArrayList<>();

    public String getNombreEstudiante() { return nombreEstudiante; }
    public void setNombreEstudiante(String nombreEstudiante) { this.nombreEstudiante = nombreEstudiante; }

    public String getCurso() { return curso; }
    public void setCurso(String curso) { this.curso = curso; }

    public BigDecimal getPromedio() { return promedio; }
    public void setPromedio(BigDecimal promedio) { this.promedio = promedio; }

    public int getAprobadas() { return aprobadas; }
    public void setAprobadas(int aprobadas) { this.aprobadas = aprobadas; }

    public int getReprobadas() { return reprobadas; }
    public void setReprobadas(int reprobadas) { this.reprobadas = reprobadas; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }

    public List<ItemBoletin> getItems() { return items; }

    public boolean isExitoso() {
        return mensaje != null && mensaje.toLowerCase().contains("correctamente");
    }
}
