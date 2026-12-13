package Ejemplo02;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class ServidorTCP {
    public static void main(String[] args) {
        try {
            // Socket para recibir las conexiones de los clientes
            ServerSocket servidor = new ServerSocket(5000);
            System.out.println("Servidor ECO esperando conexion...");

            // Esperamos a que un cliente se conecte (bloquea hasta que llegue)
            Socket socketCliente = servidor.accept();
            System.out.println("Cliente conectado");

            // Entrada: mensajes que llegan del cliente
            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(socketCliente.getInputStream())
            );

            // Salida: respuestas hacia el cliente (true = auto-flush)
            PrintWriter salida = new PrintWriter(socketCliente.getOutputStream(), true);

            // Leemos la línea enviada por el cliente
            String mensaje = entrada.readLine();
            System.out.println("Recibido: " + mensaje);

            // Respondemos con el prefijo ECO:
            salida.println("ECO: " + mensaje);

            // Cerramos la conexión con el cliente y dejamos de escuchar
            socketCliente.close();
            servidor.close();

        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }
}
