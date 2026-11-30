package Ejemplo02;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.UnknownHostException;

public class ClienteTCP {
    public static void main(String[] args) {
        try {
            //socket conexion al servidor
            Socket socket = new Socket("192.168.108", 5000);

            //entrada de mensajes del servidor
            BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            //salida de mensajes hacia el servidor
            PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);

            //escribimos al servidor
            salida.println("Hola servidor");

            //recibimos el mensaje de servidor
            String respuesta = entrada.readLine();
            System.out.println("Respuesta: " + respuesta);

            //cerramos conexion
            socket.close();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
