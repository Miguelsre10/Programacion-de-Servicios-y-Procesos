package Ejercicio05;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ManejadorCliente implements Runnable {
    private final Socket socket;
    private final GestorReservas gestor; // el MISMO objeto para todos los hilos

    public ManejadorCliente(Socket socket, GestorReservas gestor) {
        this.socket = socket;
        this.gestor = gestor;
    }

    @Override
    public void run() {
        try (BufferedReader entrada = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));
             PrintWriter salida = new PrintWriter(socket.getOutputStream(), true)) {

            String comando;
            // Conexión persistente hasta SALIR (o hasta que el cliente cierre: readLine() == null)
            while ((comando = entrada.readLine()) != null) {
                if (comando.trim().equalsIgnoreCase("SALIR")) {
                    salida.println("FIN");
                    break;
                }
                salida.println(procesar(comando));
            }

        } catch (IOException e) {
            System.err.println("Conexión finalizada: " + e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException ignorada) {
            }
            System.out.println("Cliente desconectado");
        }
    }

    // Protocolo: LISTAR | RESERVAR#plaza | CANCELAR#plaza
    private String procesar(String comando) {
        String[] partes = comando.trim().split("#");
        String operacion = partes[0].toUpperCase();

        switch (operacion) {
            case "LISTAR":
                return gestor.listar();

            case "RESERVAR":
            case "CANCELAR":
                if (partes.length != 2) {
                    return "ERROR#FORMATO_INCORRECTO";
                }
                String plaza = partes[1].trim().toUpperCase();
                if (!GestorReservas.plazaValida(plaza)) {
                    return "ERROR#PLAZA_NO_VALIDA";
                }
                if (operacion.equals("RESERVAR")) {
                    return gestor.reservar(plaza) ? "OK" : "OCUPADA";
                }
                return gestor.cancelar(plaza) ? "OK" : "ERROR#NO_RESERVADA";

            default:
                return "ERROR#COMANDO_NO_VALIDO";
        }
    }
}