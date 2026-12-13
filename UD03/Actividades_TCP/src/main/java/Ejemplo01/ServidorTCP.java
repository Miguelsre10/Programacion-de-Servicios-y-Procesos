package Ejemplo01;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class ServidorTCP {
    public static void main(String[] args) {
        try {
            //socket para establecer la conecxiones con los clientes
            ServerSocket servidor = new ServerSocket(5000);
            System.out.println("Esperando conexion...");

            //esperamos conexion de un cliente
            Socket socketCliente = servidor.accept();

            System.out.println("Cliente encontrado");

            //lectura de mensajes
            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(socketCliente.getInputStream())
            );
            String mensaje = entrada.readLine();

            //imprimimos mensaje enviado por el cliente
            System.out.println("Recibido: " + mensaje);

            //cerramos la conexion
            socketCliente.close();

        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }
}
