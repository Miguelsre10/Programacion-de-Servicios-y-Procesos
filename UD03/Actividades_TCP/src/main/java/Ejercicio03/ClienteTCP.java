package Ejercicio03;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class ClienteTCP {
    static boolean continuar = true;
    public static void main(String[] args) {
        String host = "192.168.0.110";
        int puerto = 5001;

        try {
            Socket socket = new Socket(host, puerto);

            BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);

            Scanner sc = new Scanner(System.in);

            //primero hacemos el login
            System.out.println("Login: LOGIN#[nombre]");
            String user = sc.nextLine();
            if(user.equalsIgnoreCase("salir")){
                System.out.println("Cerrando aplicacion");
                return;
            }
            salida.println("LOGIN#"+user);

            //recepcion de mensajes con un hilo
            Thread procesoRecepcion = new Thread( () -> {
                try {
                    while(continuar){
                        String mensaje = entrada.readLine();
                        System.out.println(mensaje);
                    }
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }

            });
            procesoRecepcion.start();

            // envio de mensajes
            String mensaje="";

            while (continuar) {
                mensaje = sc.nextLine();
                if(mensaje.equalsIgnoreCase("salir")){
                    continuar = false;
                }
                else {
                    salida.println("MSG#"+mensaje);
                }
            }

            procesoRecepcion.join();

            sc.close();
            salida.close();
            entrada.close();
            socket.close();

        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
