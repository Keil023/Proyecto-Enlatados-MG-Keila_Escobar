package com.enlatadosmg.entity;

import com.enlatadosmg.repository.estructura.ListaEnlazada;

import java.time.LocalDateTime;

public class Pedido {

    public enum Estado {
        PENDIENTE,
        COMPLETADO
    }

    private int numero;
    private String departamentoOrigen;
    private String departamentoDestino;
    private LocalDateTime fechaInicio;

    private Cliente cliente;
    private Repartidor repartidor;
    private Vehiculo vehiculo;

    // lista de cajas que van en este pedido
    private ListaEnlazada<Caja> cajas;

    private Estado estado;

    public Pedido() {
        this.cajas = new ListaEnlazada<>();
        this.setEstado(Estado.PENDIENTE);
        this.fechaInicio = LocalDateTime.now();
    }

    public int getNumeroCajas() {
        return cajas == null ? 0 : cajas.getTamanio();
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public String getDepartamentoOrigen() {
        return departamentoOrigen;
    }

    public void setDepartamentoOrigen(String departamentoOrigen) {
        this.departamentoOrigen = departamentoOrigen;
    }

    public String getDepartamentoDestino() {
        return departamentoDestino;
    }

    public void setDepartamentoDestino(String departamentoDestino) {
        this.departamentoDestino = departamentoDestino;
    }

    public LocalDateTime getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDateTime fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Repartidor getRepartidor() {
        return repartidor;
    }

    public void setRepartidor(Repartidor repartidor) {
        this.repartidor = repartidor;
    }

    public Vehiculo getVehiculo() {
        return vehiculo;
    }

    public void setVehiculo(Vehiculo vehiculo) {
        this.vehiculo = vehiculo;
    }

    public ListaEnlazada<Caja> getCajas() {
        return cajas;
    }

    public void setCajas(ListaEnlazada<Caja> cajas) {
        this.cajas = cajas;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    // validacion de estado por si el csv trae otra cosa
    public void setEstado(String estado) {
        String est = (estado != null) ? estado.toUpperCase() : "";
        if (est.equals("COMPLETADO")) {
            this.estado = Estado.COMPLETADO;
        } else {
            this.estado = Estado.PENDIENTE;
        }
    }
}
