package Ejercicio04;

import java.io.*;
import java.net.Socket;
import java.util.Random;

public class ManejadorCliente implements Runnable {

    private final Socket socket;

    public ManejadorCliente(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);

            Random r = new Random(System.currentTimeMillis());

            int numero_aleatorio = r.nextInt(1,101);
            int numero_recibido = 0;
            boolean adivinado = false;

            String mensaje = "";
            String[] datos;

            while (!adivinado){

                mensaje = entrada.readLine();
                datos = mensaje.strip().split("#");

                if(datos.length != 2){
                    salida.println("ERROR#FORMATO_INCORRECTO");
                }
                if (!datos[0].equals("INTENTO")){
                    salida.println("ERROR#CABECERA_NO_VALIDA");
                }

                numero_recibido = Integer.parseInt(datos[1]);
                if( numero_aleatorio > numero_recibido){
                    salida.println("MAYOR");
                }
                else if(numero_aleatorio < numero_recibido){
                    salida.println("MENOR");
                }
                else{
                    adivinado = true;
                    salida.println("CORRECTO");
                }

            }

            salida.close();
            entrada.close();
            socket.close();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
