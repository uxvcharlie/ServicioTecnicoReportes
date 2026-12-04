package com.uam.serviciotecnico.services;

/**
 * El id escrito es un entero positivo, pero no sirve para el reporte:
 * el cliente no existe o no tiene órdenes. No es un error del sistema.
 */
public class ClienteNoValidoException extends Exception {

    public ClienteNoValidoException(String mensaje) {
        super(mensaje);
    }
}
