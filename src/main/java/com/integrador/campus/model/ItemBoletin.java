package com.integrador.campus.model;

/** Una fila del boletin: materia, periodo, nota y estado de la materia. */
public class ItemBoletin {

    private String materia;
    private String periodo;
    private double nota;
    private String estadoMateria;   // APROBADA / REPROBADA

    public ItemBoletin() { }

    public ItemBoletin(String materia, String periodo, double nota, String estadoMateria) {
        this.materia = materia;
        this.periodo = periodo;
        this.nota = nota;
        this.estadoMateria = estadoMateria;
    }

    public String getMateria() { return materia; }
    public void setMateria(String materia) { this.materia = materia; }

    public String getPeriodo() { return periodo; }
    public void setPeriodo(String periodo) { this.periodo = periodo; }

    public double getNota() { return nota; }
    public void setNota(double nota) { this.nota = nota; }

    public String getEstadoMateria() { return estadoMateria; }
    public void setEstadoMateria(String estadoMateria) { this.estadoMateria = estadoMateria; }

    @Override
    public String toString() {
        return String.format("  %-22s %-12s %.2f  %s", materia, periodo, nota, estadoMateria);
    }
}
