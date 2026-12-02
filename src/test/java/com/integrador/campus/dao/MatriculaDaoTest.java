package com.integrador.campus.dao;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias individuales para MatriculaDao. */
class MatriculaDaoTest {
    @Test
    @DisplayName("Instanciación de MatriculaDao")
    void testInstanciacion() {
        assertNotNull(new MatriculaDao());
    }
}
