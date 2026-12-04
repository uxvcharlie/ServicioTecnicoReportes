package com.uam.serviciotecnico.controllers;

import com.uam.serviciotecnico.dao.ClienteDAO;
import com.uam.serviciotecnico.models.Cliente;
import com.uam.serviciotecnico.services.ClienteNoValidoException;
import com.uam.serviciotecnico.services.ReporteService;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperPrint;

import java.nio.file.Path;
import java.sql.SQLException;

/**
 * Controller de reportes-servicio.fxml.
 * La consulta a la base y la generación del reporte corren en un Task (fuera del hilo de
 * JavaFX) para que la ventana no se congele; los Alert se muestran de vuelta en el hilo de JavaFX.
 */
public class ReportesServicioController {

    @FXML private TextField txtIdCliente;
    @FXML private Button btnReporteGeneral;
    @FXML private Button btnReportePorCliente;
    @FXML private Label lblEstado;

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final ReporteService reporteService = new ReporteService();

    /** Reporte 1. No lee el TextField: funciona escriba lo que escriba el usuario. */
    @FXML
    private void generarReporteGeneral() {
        ejecutar(new Task<>() {
            @Override
            protected Resultado call() throws Exception {
                JasperPrint impreso = reporteService.generarReporteGeneral();
                Path pdf = reporteService.exportarPdf(impreso, "reporte_general_ordenes");
                return new Resultado(impreso, pdf, "Reporte general de órdenes de servicio");
            }
        });
    }

    /** Reporte 2: valida el id, comprueba el cliente y sus órdenes, y envía P_ID_CLIENTE. */
    @FXML
    private void generarReportePorCliente() {
        final int idCliente;
        try {
            idCliente = leerIdCliente(txtIdCliente.getText());
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "ID del cliente no válido", e.getMessage());
            txtIdCliente.requestFocus();
            txtIdCliente.selectAll();
            return;
        }

        ejecutar(new Task<>() {
            @Override
            protected Resultado call() throws Exception {
                Cliente cliente = clienteDAO.buscarPorId(idCliente)
                        .orElseThrow(() -> new ClienteNoValidoException(
                                "No existe ningún cliente con el ID " + idCliente + "."));
                if (clienteDAO.contarOrdenes(idCliente) == 0) {
                    throw new ClienteNoValidoException("El cliente " + idCliente + " (" + cliente.getNombre()
                            + ") existe, pero no tiene órdenes de servicio registradas.");
                }
                JasperPrint impreso = reporteService.generarReportePorCliente(idCliente);
                Path pdf = reporteService.exportarPdf(impreso, "reporte_ordenes_cliente_" + idCliente);
                return new Resultado(impreso, pdf, "Órdenes de servicio de " + cliente.getNombre());
            }
        });
    }

    /**
     * Convierte el texto del TextField en un entero positivo.
     * Lanza IllegalArgumentException con el mensaje que verá el usuario.
     */
    static int leerIdCliente(String texto) {
        String valor = texto == null ? "" : texto.trim();
        if (valor.isEmpty()) {
            throw new IllegalArgumentException("Escriba el ID del cliente para generar su reporte.");
        }
        if (!valor.matches("[+-]?\\d+")) {
            throw new IllegalArgumentException("El ID del cliente debe ser un número entero. \""
                    + valor + "\" no es un número entero.");
        }
        int id;
        try {
            id = Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El ID del cliente es demasiado grande: " + valor + ".");
        }
        if (id <= 0) {
            throw new IllegalArgumentException("El ID del cliente debe ser un entero positivo (mayor que cero).");
        }
        return id;
    }

    private void ejecutar(Task<Resultado> tarea) {
        bloquearBotones(true);
        lblEstado.setText("Generando reporte...");

        tarea.setOnSucceeded(evento -> {
            Resultado resultado = tarea.getValue();
            bloquearBotones(false);
            lblEstado.setText("PDF guardado en: " + resultado.pdf());
            reporteService.mostrar(resultado.impreso(), resultado.titulo());
        });

        tarea.setOnFailed(evento -> {
            bloquearBotones(false);
            lblEstado.setText("");
            Throwable error = tarea.getException();
            if (error instanceof ClienteNoValidoException) {
                mostrarAlerta(Alert.AlertType.WARNING, "Cliente no válido para el reporte", error.getMessage());
            } else if (error instanceof SQLException) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de conexión",
                        "No se pudo conectar con la base de datos bdservicio_tecnico.\n"
                                + "Revise que PostgreSQL esté encendido y que db.properties sea correcto.\n\n"
                                + "Detalle: " + error.getMessage());
            } else if (error instanceof JRException) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al generar el reporte",
                        "JasperReports no pudo generar el reporte.\n\nDetalle: " + error.getMessage());
            } else {
                mostrarAlerta(Alert.AlertType.ERROR, "Error inesperado",
                        "Ocurrió un error al generar el reporte.\n\nDetalle: " + error);
            }
        });

        Thread hilo = new Thread(tarea, "generador-reportes");
        hilo.setDaemon(true);
        hilo.start();
    }

    private void bloquearBotones(boolean bloquear) {
        btnReporteGeneral.setDisable(bloquear);
        btnReportePorCliente.setDisable(bloquear);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String encabezado, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle("Reportes de servicio técnico");
        alerta.setHeaderText(encabezado);
        alerta.setContentText(mensaje);
        alerta.initOwner(txtIdCliente.getScene().getWindow());
        alerta.showAndWait();
    }

    /** Lo que devuelve el Task cuando el reporte sale bien. */
    private record Resultado(JasperPrint impreso, Path pdf, String titulo) {
    }
}
