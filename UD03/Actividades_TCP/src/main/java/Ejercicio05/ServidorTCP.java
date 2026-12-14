package Ejercicio05;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ServidorTCP {
    private static final int PUERTO = 5001; // el mismo que usa ClienteTCP

    public static void main(String[] args) {
        // Un único gestor, compartido por todos los hilos
        GestorReservas gestor = new GestorReservas();

        try (ServerSocket servidor = new ServerSocket(PUERTO)) {
            System.out.println("Servidor de reservas en el puerto " + PUERTO);

            while (true) {
                System.out.println("Esperando conexion...");
                Socket cliente = servidor.accept();
                System.out.println("Cliente conectado: " + cliente.getInetAddress().getHostAddress());
                new Thread(new ManejadorCliente(cliente, gestor)).start();
            }
        } catch (IOException e) {
            System.err.println("Error en el servidor: " + e.getMessage());
        }
    }
}