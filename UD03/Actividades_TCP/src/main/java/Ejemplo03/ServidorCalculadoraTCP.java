package Ejemplo03;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ServidorCalculadoraTCP {
    // Mismo puerto que usa ClienteCalculadoraTCP
    private static final int PUERTO = 5001;

    public static void main(String[] args) {
        try {
            ServerSocket servidor = new ServerSocket(PUERTO);
            System.out.println("Servidor calculadora iniciado en el puerto " + PUERTO);

            // El hilo principal solo acepta conexiones
            while (true) {
                Socket cliente = servidor.accept();
                System.out.println("Cliente conectado: " + cliente.getInetAddress().getHostAddress());

                // Un hilo independiente atiende a cada cliente
                Thread hilo = new Thread(new ManejadorCliente(cliente));
                hilo.start();
            }
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }
}
