package Ejercicio01_UDP;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;

public class ServidorLogsUDP {

    public static void main(String[] args) {

        try {
            HashMap<String, Integer> contadorLogs = new HashMap<String, Integer>();
            contadorLogs.put("INFO", 0);
            contadorLogs.put("WARN", 0);
            contadorLogs.put("ERROR", 0);

            DatagramSocket socket = new DatagramSocket(5514);

            while(true) {
                byte[] buffer = new byte[1024];
                DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);

                socket.receive(paquete);
                String mensaje = new String(
                        paquete.getData(),
                        0,
                        paquete.getLength(),
                        StandardCharsets.UTF_8
                );

                String[] datos = mensaje.split("#");
                // ESTRUCTUTRA
                // LOG#LEVEL#APP#MENSAJE
                if (datos.length == 4 && datos[0].equals("LOG")) {
                    if(contadorLogs.containsKey(datos[1])) {
                        contadorLogs.put(datos[1], contadorLogs.get(datos[1]) +1);

                        System.out.println(paquete.getAddress().toString() + ":" +
                                paquete.getPort() + "," +
                                datos[0].trim() + "," +
                                datos[1].trim() + "," +
                                datos[2].trim() + "," +
                                "TOTAL_" + datos[1] + " = " + contadorLogs.get(datos[1]));
                    }
                    //NO SE CORRESPONDE CON UN TIPO DE LOG REGISTRADO
                }
                //HAY UN ERROR EN EL FORMATO ENVIADO

            }

            } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }
}
