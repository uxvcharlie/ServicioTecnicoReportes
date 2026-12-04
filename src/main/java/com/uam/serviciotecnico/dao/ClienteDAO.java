package com.uam.serviciotecnico.dao;

import com.uam.serviciotecnico.models.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/** Consultas sobre servicios.clientes. Siempre con PreparedStatement. */
public class ClienteDAO {

    private static final String BUSCAR_POR_ID = """
            SELECT id_cliente, nombre, telefono, correo
            FROM servicios.clientes
            WHERE id_cliente = ?""";

    private static final String CONTAR_ORDENES = """
            SELECT COUNT(*)
            FROM servicios.ordenes_servicio
            WHERE id_cliente = ?""";

    public Optional<Cliente> buscarPorId(int idCliente) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(BUSCAR_POR_ID)) {
            sentencia.setInt(1, idCliente);
            try (ResultSet fila = sentencia.executeQuery()) {
                if (!fila.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Cliente(
                        fila.getInt("id_cliente"),
                        fila.getString("nombre"),
                        fila.getString("telefono"),
                        fila.getString("correo")));
            }
        }
    }

    public int contarOrdenes(int idCliente) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(CONTAR_ORDENES)) {
            sentencia.setInt(1, idCliente);
            try (ResultSet fila = sentencia.executeQuery()) {
                fila.next();
                return fila.getInt(1);
            }
        }
    }
}
