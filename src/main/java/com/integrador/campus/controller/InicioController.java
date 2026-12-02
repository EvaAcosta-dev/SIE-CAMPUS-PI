package com.integrador.campus.controller;

import com.integrador.campus.service.InicioService;
import com.integrador.campus.service.InicioService.ResumenInicioDTO;
import com.integrador.campus.view.Modulo.InicioPanel;

/**
 * Controlador del módulo de Inicio (Dashboard).
 * Actúa como intermediario entre InicioPanel e InicioService,
 * decidiendo qué tarjetas renderizar según el rol del usuario autenticado.
 */
public class InicioController {

    private final InicioPanel vista;
    private final InicioService service;

    /** Constructor estándar para producción. */
    public InicioController(InicioPanel vista) {
        this(vista, new InicioService());
    }

    /** Constructor con inyección de dependencias para pruebas unitarias. */
    public InicioController(InicioPanel vista, InicioService service) {
        this.vista = vista;
        this.service = service;
    }

    /**
     * Consulta las métricas al servicio según el rol y actualiza InicioPanel.
     */
    public void cargarInicio(String rol) {
        try {
            ResumenInicioDTO resumen = service.obtenerResumenPorRol(rol);
            switch (resumen.getTipoVista()) {
                case "ADMIN":
                    vista.mostrarTarjetasAdmin(
                            resumen.getUsuariosPorRol(),
                            resumen.getTotalUsuarios(),
                            resumen.getTotalMatriculados()
                    );
                    break;
                case "REGISTRO_ACADEMICO":
                    vista.mostrarTarjetasRegistroAcademico(
                            resumen.getUsuariosPorRol().getOrDefault("DOCENTE", 0),
                            resumen.getUsuariosPorRol().getOrDefault("ESTUDIANTE", 0),
                            resumen.getTotalMatriculados()
                    );
                    break;
                default:
                    vista.mostrarSoloBienvenida();
                    break;
            }
        } catch (Exception ex) {
            vista.mostrarSoloBienvenida();
        }
    }
}
