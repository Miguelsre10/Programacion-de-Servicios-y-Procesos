package Ejemplo03;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ManejadorCliente implements Runnable {
    private final Socket socket;

    public ManejadorCliente(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            // Entrada: operaciones que envía el cliente
            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );

            // Salida: respuestas al cliente (true = auto-flush)
            PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);

            String mensaje;
            // Conexión persistente: se atienden operaciones hasta SALIR
            // (readLine() devuelve null si el cliente cierra la conexión)
            while ((mensaje = entrada.readLine()) != null) {
                if (mensaje.equalsIgnoreCase("SALIR")) {
                    salida.println("FIN");
                    break;
                }
                String respuesta = procesar(mensaje);
                salida.println(respuesta);
            }

            socket.close();
            System.out.println("Cliente desconectado");

        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    // Protocolo: OPERACION#numero1#numero2
    private String procesar(String mensaje) {
        try {
            String[] partes = mensaje.split("#");
            String operacion = partes[0].toUpperCase();
            double numero1 = Double.parseDouble(partes[1]);
            double numero2 = Double.parseDouble(partes[2]);

            double resultado;
            switch (operacion) {
                case "SUMA":
                    resultado = numero1 + numero2;
                    break;
                case "RESTA":
                    resultado = numero1 - numero2;
                    break;
                case "MULT":
                    resultado = numero1 * numero2;
                    break;
                case "DIV":
                    if (numero2 == 0) {
                        return "ERROR#DIVISION_POR_CERO";
                    }
                    resultado = numero1 / numero2;
                    break;
                default:
                    return "ERROR#OPERACION_NO_VALIDA";
            }
            return "RESULTADO#" + resultado;

        } catch (Exception e) {
            // Faltan campos o los números no son válidos
            return "ERROR#FORMATO_INCORRECTO";
        }
    }
}
