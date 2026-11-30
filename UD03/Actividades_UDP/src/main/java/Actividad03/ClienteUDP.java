package Actividad03;
import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class ClienteUDP {
    public static final String IP_SERVIDOR = "192.168.0.113";
    public static final int PUERTO_SERVIDOR = 5001;

    public static void main(String[] args) {
        try {
            Scanner sc = new Scanner(System.in);
            DatagramSocket socket = new DatagramSocket();

            while (true) {
                System.out.println("Introduce el nombre de dominio que desea resolver");
                String nombreDominio = sc.nextLine();

                String mensaje = "RESOLVE#" + nombreDominio;

                byte[] datos = mensaje.getBytes(StandardCharsets.UTF_8);
                DatagramPacket paquete = new DatagramPacket(
                        datos,
                        datos.length,
                        InetAddress.getByName(IP_SERVIDOR),
                        PUERTO_SERVIDOR
                );
                socket.send(paquete);


                DatagramSocket socket1 = new DatagramSocket(PUERTO_SERVIDOR);
                while (true) {
                    byte[] buffer = new byte[1024];
                    DatagramPacket paquete2 = new DatagramPacket(
                            buffer,
                            buffer.length);

                    socket1.receive(paquete2);

                    String mensaje2 = new String(paquete2.getData(), 0, paquete2.getLength(), StandardCharsets.UTF_8);

                    System.out.println(mensaje2);


                }

            }
        } catch (UnknownHostException e) {
            throw new RuntimeException(e);
        } catch (SocketException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}