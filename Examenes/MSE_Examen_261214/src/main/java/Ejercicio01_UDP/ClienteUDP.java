package Ejercicio01_UDP;

import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class ClienteUDP {
    public static void main(String[] args) {
        try {
            DatagramSocket socket = new DatagramSocket();

            String log = "LOG#INFO#algmas#FALLO 500 en /login";

            byte[] datos = log.getBytes(StandardCharsets.UTF_8);
            InetAddress ipservidor = InetAddress.getByName("localhost");

            DatagramPacket paquete =new DatagramPacket(
                    datos,
                    datos.length,
                    ipservidor,
                    5514
            );
            socket.send(paquete);
            socket.close();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
