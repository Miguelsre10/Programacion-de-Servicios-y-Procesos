package Ejemplo03;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.Scanner;

public class ClienteCalculadoraTCP {
    public static void main(String[] args) {
        try {
            Socket socket = new Socket("192.168.0.107", 5001);

            //Salida/Entrada de conexion con el servidor
            BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);

            Scanner sc = new Scanner(System.in);

            System.out.println("Introduce 'SALIR' para cerrar la conexion");
            while (true) {
                System.out.print("Operación: ");
                String mensaje = sc.nextLine();

                salida.println(mensaje.trim());

                String respuesta = entrada.readLine();
                System.out.println("Servidor: " + respuesta);

                if (mensaje.equalsIgnoreCase("SALIR")) {
                    break;
                }
            }

            //cerramos la conexion
            socket.close();;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
