package com.integrador.campus.dao;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias individuales para AsistenciaDao. */
class AsistenciaDaoTest {
    @Test
    @DisplayName("Instanciación de AsistenciaDao")
    void testInstanciacion() {
        assertNotNull(new AsistenciaDao());
    }
}
