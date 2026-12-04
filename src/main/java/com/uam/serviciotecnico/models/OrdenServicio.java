package com.uam.serviciotecnico.models;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Fila de servicios.ordenes_servicio. Cada orden pertenece a un solo cliente. */
public class OrdenServicio {

    private final int idOrden;
    private final int idCliente;
    private final LocalDate fechaOrden;
    private final String tipoServicio;
    private final BigDecimal costo;
    private final String estado;

    public OrdenServicio(int idOrden, int idCliente, LocalDate fechaOrden,
                         String tipoServicio, BigDecimal costo, String estado) {
        this.idOrden = idOrden;
        this.idCliente = idCliente;
        this.fechaOrden = fechaOrden;
        this.tipoServicio = tipoServicio;
        this.costo = costo;
        this.estado = estado;
    }

    public int getIdOrden() { return idOrden; }
    public int getIdCliente() { return idCliente; }
    public LocalDate getFechaOrden() { return fechaOrden; }
    public String getTipoServicio() { return tipoServicio; }
    public BigDecimal getCosto() { return costo; }
    public String getEstado() { return estado; }
}
