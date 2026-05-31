package com.enlatadosmg.repository;

import com.enlatadosmg.entity.Usuario;
import com.enlatadosmg.repository.estructura.ListaEnlazada;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class UsuarioRepository {

    private final ListaEnlazada<Usuario> lista = new ListaEnlazada<>();

    public synchronized Usuario save(Usuario usuario) {
        lista.agregar(usuario);
        return usuario;
    }

    public synchronized boolean deleteById(String id) {
        return lista.eliminar(u -> u.getId().equals(id));
    }

    public Usuario findById(String id) {
        return lista.buscar(u -> u.getId().equals(id));
    }

    // busca por id y contrasenia para el login
    public Usuario findByIdAndPassword(String id, String contrasenia) {
        return lista.buscar(u ->
                u.getId().equals(id) && u.getContrasenia().equals(contrasenia));
    }

    public boolean existsById(String id) {
        return findById(id) != null;
    }

    public List<Usuario> findAll() {
        List<Usuario> resultado = new ArrayList<>();
        lista.recorrer(resultado::add);
        return resultado;
    }

    public int count() {
        return lista.getTamanio();
    }

    public ListaEnlazada<Usuario> getEstructura() {
        return lista;
    }
}
