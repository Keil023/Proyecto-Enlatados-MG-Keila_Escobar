package com.enlatadosmg.entity;

public class Cliente {

    private String cui;
    private String nombre;
    private String apellido;
    private String telefono;
    private String direccion;

    public Cliente() {
    }

    public Cliente(String cui, String nombre, String apellido,
                   String telefono, String direccion) {
        this.cui = cui;
        this.nombre = nombre;
        this.apellido = apellido;
        this.telefono = telefono;
        this.direccion = direccion;
    }

    public String getCui() {
        return cui;
    }

    public void setCui(String cui) {
        this.cui = cui;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    @Override
    public String toString() {
        return cui + " - " + nombre + " " + apellido;
    }
}
