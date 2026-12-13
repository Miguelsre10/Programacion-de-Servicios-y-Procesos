package Ejercicio03;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;

public class ManejadorCliente implements Runnable {
    private final Socket socket;
    private final List<ManejadorCliente> clientes; // compartida entre todos los hilos
    private PrintWriter salida;
    private String nombre;

    public ManejadorCliente(Socket socket, List<ManejadorCliente> clientes) {
        this.socket = socket;
        this.clientes = clientes;
    }

    @Override
    public void run() {
        try {
            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
            salida = new PrintWriter(socket.getOutputStream(), true);

            // 1. El primer mensaje debe ser LOGIN#nombre
            String linea = entrada.readLine();
            if (linea == null || !linea.toUpperCase().startsWith("LOGIN#")
                    || linea.substring(6).trim().isEmpty()) {
                salida.println("ERROR#LOGIN_REQUERIDO");
                return; // el finally cierra el socket
            }
            nombre = linea.substring(6).trim();

            // Registrar al cliente en la colección compartida
            synchronized (clientes) {
                clientes.add(this);
            }
            salida.println("Bienvenido al chat, " + nombre + ". Escribe SALIR para salir.");
            difundir("* " + nombre + " se ha unido al chat");
            System.out.println(nombre + " conectado");

            // 2. Conexión persistente: MSG#texto o SALIR
            while ((linea = entrada.readLine()) != null) {
                if (linea.equalsIgnoreCase("SALIR")) {
                    salida.println("FIN");
                    break;
                } else if (linea.toUpperCase().startsWith("MSG#")) {
                    difundir(nombre + ": " + linea.substring(4));
                } else {
                    salida.println("ERROR#COMANDO_NO_VALIDO");
                }
            }

        } catch (IOException e) {
            System.err.println("Conexión finalizada (" + nombre + "): " + e.getMessage());
        } finally {
            // Primero se elimina de la colección y después se cierra el socket
            synchronized (clientes) {
                clientes.remove(this);
            }
            if (nombre != null) {
                difundir("* " + nombre + " ha salido del chat");
                System.out.println(nombre + " desconectado");
            }
            try {
                socket.close();
            } catch (IOException ignorada) {
            }
        }
    }

    // Envía el mensaje a todos los clientes activos excepto a este
    private void difundir(String mensaje) {
        synchronized (clientes) {
            for (ManejadorCliente c : clientes) {
                if (c != this) {
                    c.enviar(mensaje);
                }
            }
        }
    }

    private void enviar(String mensaje) {
        salida.println(mensaje);
    }
}
