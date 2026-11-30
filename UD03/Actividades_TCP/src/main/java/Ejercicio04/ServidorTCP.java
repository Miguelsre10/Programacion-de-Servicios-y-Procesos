package Ejercicio04;
import java.net.ServerSocket;
import java.net.Socket;

public class ServidorTCP {
    public static void main(String[] args) {
        try {
            ServerSocket servidor = new ServerSocket(5001);
            System.out.println("Servidor iniciado");

            while (true) {
                System.out.println("Esperando conexion...");
                Socket cliente = servidor.accept();

                Thread hilo = new Thread( new ManejadorCliente(cliente) );

                hilo.start();
                System.out.println("Conexion realizada");
            }

        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }
}
