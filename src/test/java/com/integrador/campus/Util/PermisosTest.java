package com.integrador.campus.Util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para la matriz de permisos por rol en Permisos.
 */
class PermisosTest {

    @Test
    @DisplayName("ADMIN y REGISTRO ACADEMICO tienen acceso a módulos de gestión")
    void testPermisosAdministrativos() {
        assertTrue(Permisos.puedeAcceder("ADMIN", "Usuarios"));
        assertTrue(Permisos.puedeAcceder("ADMIN", "Matrículas"));
        assertTrue(Permisos.puedeAcceder("REGISTRO ACADEMICO", "Matrículas"));
        assertFalse(Permisos.puedeAcceder("REGISTRO ACADEMICO", "Usuarios"));
    }

    @Test
    @DisplayName("DOCENTE, PADRE y ESTUDIANTE tienen acceso restringido a sus módulos")
    void testPermisosDocentePadreEstudiante() {
        assertTrue(Permisos.puedeAcceder("DOCENTE", "Notas"));
        assertFalse(Permisos.puedeAcceder("DOCENTE", "Usuarios"));

        assertTrue(Permisos.puedeAcceder("PADRE", "Boletines"));
        assertFalse(Permisos.puedeAcceder("PADRE", "Matrículas"));

        assertTrue(Permisos.puedeAcceder("ESTUDIANTE", "Notas"));
        assertFalse(Permisos.puedeAcceder("ESTUDIANTE", "Convivencia"));
    }

    @Test
    @DisplayName("Roles nulos o desconocidos son denegados")
    void testRolNuloODesconocido() {
        assertFalse(Permisos.puedeAcceder(null, "Inicio"));
        assertFalse(Permisos.puedeAcceder("INVITADO", "Inicio"));
    }
}
