package Actividad04;

import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Random;

public class SensorUDP {
    public static final String IP_SERVIDOR = "localhost";
    public static final int PUERTO_SERVIDOR = 5001;

    public static void main(String[] args) {
        // El ID se puede pasar como argumento para lanzar varios sensores
        String id = args.length > 0 ? args[0] : "1";
        Random random = new Random();

        try (DatagramSocket socket = new DatagramSocket()) {
            InetAddress servidor = InetAddress.getByName(IP_SERVIDOR);
            socket.setSoTimeout(1000);

            while (true) {
                double temperatura = 15 + random.nextDouble() * 15;
                String mensaje = String.format(Locale.US, "TEMP#%s#%.1f", id, temperatura);
                byte[] datos = mensaje.getBytes(StandardCharsets.UTF_8);
                socket.send(new DatagramPacket(datos, datos.length, servidor, PUERTO_SERVIDOR));

                byte[] buffer = new byte[1024];
                DatagramPacket respuesta = new DatagramPacket(buffer, buffer.length);
                try {
                    socket.receive(respuesta);
                    System.out.println(mensaje + " -> " + new String(respuesta.getData(), 0,
                            respuesta.getLength(), StandardCharsets.UTF_8));
                } catch (SocketTimeoutException e) {
                    System.out.println(mensaje + " -> sin confirmación");
                }

                Thread.sleep(2000);
            }
        } catch (IOException e) {
            System.err.println("Error en el sensor: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
