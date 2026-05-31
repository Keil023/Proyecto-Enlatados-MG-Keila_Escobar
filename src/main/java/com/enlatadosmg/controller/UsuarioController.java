package com.enlatadosmg.controller;

import com.enlatadosmg.entity.Usuario;
import com.enlatadosmg.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    public Usuario registrarUsuario(String id, String nombre,
                                    String apellido, String contrasenia) {
        return usuarioService.registrar(id, nombre, apellido, contrasenia);
    }

    public boolean eliminarUsuario(String id) {
        return usuarioService.eliminar(id);
    }

    public Usuario obtenerUsuario(String id) {
        return usuarioService.obtener(id);
    }

    // delega a autenticarIterando para recorrer la lista enlazada
    public Usuario autenticarUsuario(String id, String contrasenia) {
        return usuarioService.autenticarIterando(id, contrasenia);
    }

    public List<Usuario> listarUsuarios() {
        return usuarioService.listarTodos();
    }
}
