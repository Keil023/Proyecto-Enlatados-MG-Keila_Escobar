package com.enlatadosmg.controller;

import com.enlatadosmg.entity.Usuario;
import com.vaadin.flow.server.VaadinSession;

public final class SesionUsuario {

    private static final String ATRIBUTO_USUARIO = "usuarioAutenticado";

    private SesionUsuario() {
    }

    public static void iniciar(Usuario usuario) {
        VaadinSession sesion = VaadinSession.getCurrent();
        if (sesion != null) {
            sesion.setAttribute(ATRIBUTO_USUARIO, usuario);
        }
    }

    public static Usuario obtenerActual() {
        VaadinSession sesion = VaadinSession.getCurrent();
        if (sesion == null) {
            return null;
        }
        return (Usuario) sesion.getAttribute(ATRIBUTO_USUARIO);
    }

    public static boolean estaAutenticado() {
        return obtenerActual() != null;
    }

    // borra el usuario de la sesion al hacer logout
    public static void cerrar() {
        VaadinSession sesion = VaadinSession.getCurrent();
        if (sesion != null) {
            sesion.setAttribute(ATRIBUTO_USUARIO, null);
        }
    }
}
