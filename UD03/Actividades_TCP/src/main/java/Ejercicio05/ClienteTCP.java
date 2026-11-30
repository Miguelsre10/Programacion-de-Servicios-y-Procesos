package Ejercicio05;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class ClienteTCP {
    public static void main(String[] args) {
        String host = "192.168.0.117";
        int puerto = 5001;

        try {
            Socket socket = new Socket(host, puerto);

            BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);

            Scanner sc = new Scanner(System.in);


            /*Thread procesoRecepcion = new Thread( () -> {
                try {
                    while(continuar){
                        String mensaje = entrada.readLine();
                        System.out.println(mensaje);
                    }
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }

            });
            procesoRecepcion.start();*/

            // envio de mensajes
            boolean continuar = true;
            String mensaje="";
            while (continuar) {
                mensaje = sc.nextLine();
                if(mensaje.equalsIgnoreCase("salir")){
                    continuar = false;
                }
                else {
                    salida.println(mensaje);
                }
                String mensaje_r = entrada.readLine();
                System.out.println(mensaje_r);
            }

/*
            // envio con menu
            int opcion = 0;
            while (continuar) {
                System.out.println("---- RESERVA DE PLAZAS ----");
                System.out.println("1. RESERVAR");
                System.out.println("2. CANCELAR");
                System.out.println("3. LISTAR");
                System.out.println("3. SALIR");
                opcion = sc.nextInt();
                sc.nextLine();

                switch (opcion){
                    case 1:
                        System.out.println("Escriba la plaza que desea reservar");
                        salida.println("RESRVAR#"+sc.nextLine());
                        break;
                    case 2:
                        System.out.println("Escriba la plaza cuya reserva desea cancelar");
                        salida.println("CANCELAR#"+sc.nextLine());
                        break;
                    case 3:
                        salida.println("LISTAR");
                        break;
                    case 4:
                        continuar = false;
                        salida.println("SALIR");
                        System.out.println("Cerrando aplicacion");
                        break;
                }
                mensaje = entrada.readLine();
                System.out.println(mensaje);
            }
*/
            //procesoRecepcion.join();

            sc.close();
            salida.close();
            entrada.close();
            socket.close();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
