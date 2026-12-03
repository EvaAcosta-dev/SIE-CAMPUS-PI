package com.integrador.campus.dao;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias individuales para ConvivenciaDao. */
class ConvivenciaDaoTest {
    @Test
    @DisplayName("Instanciación de ConvivenciaDao")
    void testInstanciacion() {
        assertNotNull(new ConvivenciaDao());
    }
}
