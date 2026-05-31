package com.enlatadosmg.service;

import com.enlatadosmg.entity.Usuario;
import com.enlatadosmg.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    public Usuario registrar(String id, String nombre,
                             String apellido, String contrasenia) {
        if (usuarioRepository.existsById(id)) {
            throw new IllegalArgumentException("El usuario ya existe: " + id);
        }
        Usuario usuario = new Usuario(id, nombre, apellido, contrasenia);
        return usuarioRepository.save(usuario);
    }

    public Usuario autenticar(String id, String contrasenia) {
        return usuarioRepository.findByIdAndPassword(id, contrasenia);
    }

    // recorre la lista uno por uno buscando el usuario
    public Usuario autenticarIterando(String id, String contrasenia) {
        for (Usuario candidato : usuarioRepository.findAll()) {
            if (candidato.getId().equals(id)
                    && candidato.getContrasenia().equals(contrasenia)) {
                return candidato;
            }
        }
        return null;
    }

    public Usuario obtener(String id) {
        return usuarioRepository.findById(id);
    }

    public boolean eliminar(String id) {
        return usuarioRepository.deleteById(id);
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }
}
