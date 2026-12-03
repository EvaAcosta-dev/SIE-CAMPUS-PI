package com.integrador.campus.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias individuales para el modelo Boletin. */
class BoletinTest {
    @Test
    @DisplayName("Getters y setters de Boletin")
    void testBoletin() {
        Boletin b = new Boletin();
        b.setIdBoletin(1);
        b.setIdEstudiante(8);
        b.setIdCurso(2);
        b.setAnioLectivo(2026);
        b.setPeriodo("Periodo 1");
        b.setPromedioGeneral(4.3);
        b.setAprobadas(6);
        b.setReprobadas(0);
        b.setEstadoBoletin("GENERADO");
        assertEquals(1, b.getIdBoletin());
        assertEquals(4.3, b.getPromedioGeneral());
        assertEquals(6, b.getAprobadas());
        assertEquals("GENERADO", b.getEstadoBoletin());
    }
}
