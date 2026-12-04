package com.uam.serviciotecnico.dao;

import com.uam.serviciotecnico.models.OrdenServicio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Consultas sobre servicios.ordenes_servicio, en el mismo orden que usan los reportes. */
public class OrdenServicioDAO {

    private static final String LISTAR_TODAS = """
            SELECT id_orden, id_cliente, fecha_orden, tipo_servicio, costo, estado
            FROM servicios.ordenes_servicio
            ORDER BY fecha_orden, id_orden""";

    private static final String LISTAR_POR_CLIENTE = """
            SELECT id_orden, id_cliente, fecha_orden, tipo_servicio, costo, estado
            FROM servicios.ordenes_servicio
            WHERE id_cliente = ?
            ORDER BY fecha_orden, id_orden""";

    public List<OrdenServicio> listarTodas() throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(LISTAR_TODAS);
             ResultSet filas = sentencia.executeQuery()) {
            return leer(filas);
        }
    }

    public List<OrdenServicio> listarPorCliente(int idCliente) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(LISTAR_POR_CLIENTE)) {
            sentencia.setInt(1, idCliente);
            try (ResultSet filas = sentencia.executeQuery()) {
                return leer(filas);
            }
        }
    }

    private List<OrdenServicio> leer(ResultSet filas) throws SQLException {
        List<OrdenServicio> ordenes = new ArrayList<>();
        while (filas.next()) {
            ordenes.add(new OrdenServicio(
                    filas.getInt("id_orden"),
                    filas.getInt("id_cliente"),
                    filas.getDate("fecha_orden").toLocalDate(),
                    filas.getString("tipo_servicio"),
                    filas.getBigDecimal("costo"),
                    filas.getString("estado")));
        }
        return ordenes;
    }
}
