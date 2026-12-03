package com.integrador.campus.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias de validaciones básicas para BoletinService.
 */
class BoletinServiceTest {

    private final BoletinService service = new BoletinService();

    @Test
    @DisplayName("Debe rechazar generación de boletín con parámetros inválidos")
    void testGenerarBoletinParametrosInvalidos() {
        assertThrows(IllegalArgumentException.class, () ->
                service.generarBoletin(1, 1, 0, 1, 2026, "Periodo 1"));
        assertThrows(IllegalArgumentException.class, () ->
                service.generarBoletin(1, 1, 1, 0, 2026, "Periodo 1"));
        assertThrows(IllegalArgumentException.class, () ->
                service.generarBoletin(1, 1, 1, 1, 2026, ""));
    }

    @Test
    @DisplayName("Debe rechazar cambio de estado o eliminación con ID inválido")
    void testActualizarEstadoYEliminarInvalido() {
        assertThrows(IllegalArgumentException.class, () -> service.actualizarEstadoBoletin(0, "PUBLICADO"));
        assertThrows(IllegalArgumentException.class, () -> service.actualizarEstadoBoletin(1, ""));
        assertThrows(IllegalArgumentException.class, () -> service.eliminarBoletin(0));
    }

    @Test
    @DisplayName("Debe rechazar exportación PDF sin archivo destino o sin estudiante/periodo")
    void testExportarPdfValidaciones() {
        assertThrows(IllegalArgumentException.class, () ->
                service.exportarBoletinPDF(null, 1, "Ana", "601", 2026, "Periodo 1"));
        assertThrows(IllegalArgumentException.class, () ->
                service.exportarBoletinPDF(new File("boletin.pdf"), 0, "Ana", "601", 2026, "Periodo 1"));
        assertThrows(IllegalArgumentException.class, () ->
                service.exportarBoletinPDF(new File("boletin.pdf"), 1, "Ana", "601", 2026, ""));
    }
}
