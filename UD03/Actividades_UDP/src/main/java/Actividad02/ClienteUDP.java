package Actividad02;

import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class ClienteUDP {
    public static void main(String[] args) {
        try {
            InetAddress ipservidor = InetAddress.getByName("localhost");
            //InetAddress ip = InetAddress.getByAddress();
            DatagramSocket socket = new DatagramSocket();
            byte[] join = ("JOIN").getBytes(StandardCharsets.UTF_8);
            DatagramPacket envio = new DatagramPacket(
                    join,
                    join.length,
                    ipservidor,
                    5000
            );
            socket.send(envio);

            //recibimos y mostramos los frames
            while(true){
                byte[] buffer = new byte[1024];
                DatagramPacket frameP = new DatagramPacket(buffer, buffer.length);

                socket.receive(frameP);
                String frame = new String(
                        frameP.getData(),
                        0,
                        frameP.getLength(),
                        StandardCharsets.UTF_8
                );
                System.out.println(frame);

            }


        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
