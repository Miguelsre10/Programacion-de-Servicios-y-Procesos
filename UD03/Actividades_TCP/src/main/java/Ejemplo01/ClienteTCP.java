package Ejemplo01;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;

public class ClienteTCP {
    public static void main(String[] args) {
        try {
            // Conexión al servidor (mismo equipo, puerto 5000)
            Socket socket = new Socket("localhost", 5000);

            // Flujo de salida con auto-flush para que println() envíe al instante
            PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);

            // Enviamos una línea de texto al servidor
            salida.println("Hola servidor");
            System.out.println("Mensaje enviado");

            // Cerramos la conexión
            socket.close();

        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }
}
