package com.uam.serviciotecnico.models;

/** Fila de servicios.clientes. */
public class Cliente {

    private final int idCliente;
    private final String nombre;
    private final String telefono;
    private final String correo;

    public Cliente(int idCliente, String nombre, String telefono, String correo) {
        this.idCliente = idCliente;
        this.nombre = nombre;
        this.telefono = telefono;
        this.correo = correo;
    }

    public int getIdCliente() { return idCliente; }
    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }
    public String getCorreo() { return correo; }

    @Override
    public String toString() {
        return idCliente + " - " + nombre;
    }
}
