package com.enlatadosmg.entity;

public class Repartidor {

    private String cui;
    private String nombre;
    private String apellido;
    private String licencia;
    private String telefono;

    public Repartidor() {
    }

    public Repartidor(String cui, String nombre, String apellido,
                      String licencia, String telefono) {
        this.cui = cui;
        this.nombre = nombre;
        this.apellido = apellido;
        this.setLicencia(licencia);
        this.telefono = telefono;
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

    public String getLicencia() {
        return licencia;
    }

    public void setLicencia(String licencia) {
        String lic = (licencia != null) ? licencia.toUpperCase() : "";
        if (lic.equals("A") || lic.equals("B") || lic.equals("C")) {
            this.licencia = lic;
        } else {
            throw new IllegalArgumentException("Licencia invalida: " + licencia);
        }
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    @Override
    public String toString() {
        return cui + " - " + nombre + " " + apellido + " (Lic. " + licencia + ")";
    }
}
