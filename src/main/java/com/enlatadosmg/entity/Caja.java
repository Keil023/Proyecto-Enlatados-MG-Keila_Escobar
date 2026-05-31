package com.enlatadosmg.entity;

import java.time.LocalDateTime;

public class Caja {

    private int correlativo;
    private LocalDateTime fechaIngreso;

    public Caja() {
    }

    public Caja(int correlativo, LocalDateTime fechaIngreso) {
        this.correlativo = correlativo;
        this.fechaIngreso = fechaIngreso;
    }

    public int getCorrelativo() {
        return correlativo;
    }

    public void setCorrelativo(int correlativo) {
        this.correlativo = correlativo;
    }

    public LocalDateTime getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDateTime fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    @Override
    public String toString() {
        return "Caja #" + correlativo;
    }
}
