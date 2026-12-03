package com.integrador.campus.dao;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias individuales para CalificacionDao. */
class CalificacionDaoTest {
    @Test
    @DisplayName("Instanciación de CalificacionDao")
    void testInstanciacion() {
        assertNotNull(new CalificacionDao());
    }
}
