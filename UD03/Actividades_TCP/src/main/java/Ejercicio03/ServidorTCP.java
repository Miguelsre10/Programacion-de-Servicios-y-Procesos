package Ejercicio03;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class ServidorTCP {
    // Mismo puerto que usa ClienteTCP
    private static final int PUERTO = 5001;

    public static void main(String[] args) {
        // Colección compartida por todos los hilos con los clientes activos.
        // Todos los accesos se hacen dentro de synchronized (clientes).
        List<ManejadorCliente> clientes = new ArrayList<>();

        try (ServerSocket servidor = new ServerSocket(PUERTO)) {
            System.out.println("Servidor de chat en el puerto " + PUERTO);

            // El hilo principal solo acepta conexiones
            while (true) {
                Socket socket = servidor.accept();
                System.out.println("Conexión desde " + socket.getInetAddress().getHostAddress());
                new Thread(new ManejadorCliente(socket, clientes)).start();
            }
        } catch (IOException e) {
            System.err.println("Error en el servidor: " + e.getMessage());
        }
    }
}
