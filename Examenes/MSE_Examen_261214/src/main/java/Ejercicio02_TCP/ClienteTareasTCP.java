package Ejercicio02_TCP;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ClienteTareasTCP {
    public static void main(String[] args) {
        String host = "localhost";
        int puerto = 6000;

        try
        (
            Socket socket = new Socket(host, puerto);
             BufferedReader entrada = new BufferedReader(
                     new InputStreamReader(socket.getInputStream()));
             PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);
             Scanner sc = new Scanner(System.in)
        ) {

            boolean continuar = true;
            String mensaje;

            while (continuar){
                mensaje = sc.nextLine();
                // si enviamos "EXIT" cancelar = false para salir del bucle
                if(mensaje.equals("EXIT")){
                    continuar = false;
                }

                // enviamos el comando
                // si es salir, el servidor cerrara la conexion
                salida.println(mensaje);

                // se recibe la respuesta del servidor
                String respuesta = entrada.readLine();

                /*
                StringBuilder stb = new StringBuilder();
                String parte = "";
                while ( (parte = entrada.readLine()) != null ){
                    stb.append(parte + "\n");
                }
                String respuesta = stb.toString();
*/

                // si no se recibe nada, se ha cerrado la conexion
                if (respuesta == null) {
                    System.out.println("Se ha cerrado la conexion");
                    break;
                }
                //mostarmos la respuesta del servidor
                System.out.println("Servidor: \n" + respuesta);

            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
