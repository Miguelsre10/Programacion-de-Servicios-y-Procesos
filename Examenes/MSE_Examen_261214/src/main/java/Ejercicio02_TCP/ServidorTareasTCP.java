package Ejercicio02_TCP;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

public class ServidorTareasTCP {


    public static void main(String[] args) {

        try (ServerSocket servidor = new ServerSocket(6000)) {
            ArrayList<String> ListaTareas = new ArrayList<>();

            System.out.println("Servidor de reservas en el puerto " + 6000);

            while (true) {
                System.out.println("Esperando conexion...");
                Socket cliente = servidor.accept();
                System.out.println("Cliente conectado: " + cliente.getInetAddress().getHostAddress());
                new Thread(new HiloClienteTareas(ListaTareas, cliente)).start();
            }
        } catch (IOException e) {
            System.err.println("Error en el servidor: " + e.getMessage());
        }

    }
}
