package Ejercicio02;

import java.io.File;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ServidorTCP {
    private static final int PUERTO = 5000;
    private static final String CARPETA = "ficheros_servidor";

    public static void main(String[] args) {
        // Carpeta con los ficheros disponibles para descargar
        File carpeta = new File(CARPETA);
        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }

        try (ServerSocket servidor = new ServerSocket(PUERTO)) {
            System.out.println("Servidor de descarga en el puerto " + PUERTO);
            System.out.println("Carpeta de ficheros: " + carpeta.getAbsolutePath());

            // El hilo principal solo acepta conexiones
            while (true) {
                Socket cliente = servidor.accept();
                System.out.println("Cliente conectado: " + cliente.getInetAddress().getHostAddress());
                new Thread(new ManejadorCliente(cliente, carpeta)).start();
            }
        } catch (IOException e) {
            System.err.println("Error en el servidor: " + e.getMessage());
        }
    }
}
