package com.integrador.campus.dao;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias individuales para AsignacionDocenteDao. */
class AsignacionDocenteDaoTest {
    @Test
    @DisplayName("Instanciación de AsignacionDocenteDao")
    void testInstanciacion() {
        assertNotNull(new AsignacionDocenteDao());
    }
}
