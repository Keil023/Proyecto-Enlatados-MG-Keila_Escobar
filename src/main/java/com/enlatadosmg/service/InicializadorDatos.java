package com.enlatadosmg.service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class InicializadorDatos {

    @Autowired
    private UsuarioService usuarioService;

    @PostConstruct
    public void inicializar() {
        try {
            usuarioService.registrar("admin", "Administrador", "Sistema", "admin123");
        } catch (IllegalArgumentException ignorada) {
            // ya existe, no pasa nada
        }
    }
}
