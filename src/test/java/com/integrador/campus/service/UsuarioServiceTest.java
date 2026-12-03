package com.integrador.campus.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias de validaciones básicas para UsuarioService (Perfil y Cambio de Contraseña).
 */
class UsuarioServiceTest {

    private final UsuarioService service = new UsuarioService();

    @Test
    @DisplayName("Debe rechazar consulta de perfil con ID de usuario inválido")
    void testObtenerPerfilIdInvalido() {
        assertThrows(IllegalArgumentException.class, () -> service.obtenerPerfilUsuario(0));
        assertThrows(IllegalArgumentException.class, () -> service.obtenerPerfilUsuario(-5));
    }

    @Test
    @DisplayName("Debe rechazar cambio de contraseña con campos vacíos, desiguales o muy cortos")
    void testCambiarContrasenaValidacionesBasicas() {
        // Sesión inválida
        assertThrows(IllegalArgumentException.class, () ->
                service.cambiarContrasena(0, "1234", "abcd", "abcd"));

        // Campos vacíos
        assertThrows(IllegalArgumentException.class, () ->
                service.cambiarContrasena(1, "", "abcd", "abcd"));

        // Confirmación no coincide
        assertThrows(IllegalArgumentException.class, () ->
                service.cambiarContrasena(1, "actual", "nueva123", "otra123"));

        // Longitud menor a 4 caracteres
        assertThrows(IllegalArgumentException.class, () ->
                service.cambiarContrasena(1, "actual", "123", "123"));
    }
}
