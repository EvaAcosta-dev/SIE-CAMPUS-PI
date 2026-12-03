package com.integrador.campus.dao;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias individuales para BoletinDao. */
class BoletinDaoTest {
    @Test
    @DisplayName("Instanciación de BoletinDao")
    void testInstanciacion() {
        assertNotNull(new BoletinDao());
    }
}
