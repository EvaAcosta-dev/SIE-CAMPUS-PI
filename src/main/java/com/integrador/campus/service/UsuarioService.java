package com.integrador.campus.service;

import com.integrador.campus.dao.UsuarioDao;
import com.integrador.campus.model.Usuario;

import java.sql.SQLException;

/**
 * Capa Service para la gestión del Perfil del Usuario autenticado y cambio de contraseña.
 */
public class UsuarioService {

    private final UsuarioDao usuarioDao = new UsuarioDao();

    /**
     * Obtiene la información completa (solo lectura) del usuario autenticado.
     */
    public Usuario obtenerPerfilUsuario(int idUsuario) throws SQLException {
        if (idUsuario <= 0) {
            throw new IllegalArgumentException("Identificador de usuario inválido.");
        }
        Usuario usuario = usuarioDao.buscarPorId(idUsuario);
        if (usuario == null) {
            throw new IllegalArgumentException("No se encontró el perfil del usuario en el sistema.");
        }
        return usuario;
    }

    /**
     * Valida la contraseña actual, verifica la confirmación y actualiza la contraseña cifrada en BD.
     */
    public void cambiarContrasena(
            int idUsuario, String contrasenaActual, String nuevaContrasena, String confirmarContrasena) throws Exception {

        if (idUsuario <= 0) {
            throw new IllegalArgumentException("Sesión de usuario no válida.");
        }
        if (contrasenaActual == null || contrasenaActual.trim().isEmpty() ||
            nuevaContrasena == null || nuevaContrasena.trim().isEmpty() ||
            confirmarContrasena == null || confirmarContrasena.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe diligenciar todos los campos de contraseña.");
        }
        if (!nuevaContrasena.equals(confirmarContrasena)) {
            throw new IllegalArgumentException("La nueva contraseña y su confirmación no coinciden.");
        }
        if (nuevaContrasena.trim().length() < 4) {
            throw new IllegalArgumentException("La nueva contraseña debe tener al menos 4 caracteres.");
        }
        if (!usuarioDao.verificarContrasenaActual(idUsuario, contrasenaActual)) {
            throw new IllegalArgumentException("La contraseña actual ingresada es incorrecta.");
        }
        if (!usuarioDao.actualizarContrasena(idUsuario, nuevaContrasena.trim())) {
            throw new Exception("No fue posible actualizar la contraseña en la base de datos.");
        }
    }

    /**
     * Obtiene el conteo de usuarios registrados desglosado por cada rol.
     */
    public java.util.Map<String, Integer> contarUsuariosPorRol() throws SQLException {
        return usuarioDao.contarUsuariosPorRol();
    }
}
