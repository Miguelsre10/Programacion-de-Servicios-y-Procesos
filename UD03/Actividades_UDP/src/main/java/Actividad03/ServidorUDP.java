package Actividad03;

import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;

public class ServidorUDP {
    public static void main(String[] args) {
        try {
            //iniciamos las listas
            HashMap<String, String> tablaDNS = new HashMap<>();
            LlenarTablasDNS(tablaDNS);

            //crear socket
            DatagramSocket socket = new DatagramSocket(5001);

            while(true){
                //recibimos el paquete
                byte[] buffer = new byte[1024];
                DatagramPacket consulta = new DatagramPacket(buffer, buffer.length);

                socket.receive(consulta);

                System.out.println("recibido");

                //abrimos hilo
                Thread procesoDNS = new Thread(() -> {

                try {
                    String mensaje = new String(
                            consulta.getData(),
                            0,
                            consulta.getLength(),
                            StandardCharsets.UTF_8
                    );

                    InetAddress ip_envio = consulta.getAddress();
                    //int puerto = consulta.getPort();

                    String dominio = mensaje.split("#")[1];

                    //resolvemos la ip
                    String ip="";
                    if( (ip = tablaDNS.get(dominio))  != null ){
                        ip = "IP#" + ip;
                    }
                    else {
                        ip = "NOT_FOUND";
                    }
                    //respuesta generada
                    System.out.println();

                    byte[] datosEnvio = ip.getBytes(StandardCharsets.UTF_8);
                    DatagramPacket envio = new DatagramPacket(
                            datosEnvio,
                            datosEnvio.length,
                            InetAddress.getByName(ip_envio.toString().replace("/", "")),
                            5001
                    );
                    socket.send(envio);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }

                });
                procesoDNS.start();
            }


        } catch (SocketException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static void LlenarTablasDNS(HashMap<String, String> tablaDNS) {
        tablaDNS.put("www.google.com", "142.250.184.14");
        tablaDNS.put("www.youtube.com", "142.250.185.78");
        tablaDNS.put("www.facebook.com", "157.240.241.35");
        tablaDNS.put("www.instagram.com", "157.240.241.174");
        tablaDNS.put("www.amazon.com", "205.251.242.103");
        tablaDNS.put("www.netflix.com", "54.160.93.12");
        tablaDNS.put("www.twitter.com", "104.244.42.1");
        tablaDNS.put("www.microsoft.com", "20.70.246.20");
        tablaDNS.put("www.apple.com", "17.253.144.10");
        tablaDNS.put("www.wikipedia.org", "208.80.154.224");

        // Dominios inventados para pruebas
        tablaDNS.put("www.ejemplo.com", "192.168.1.10");
        tablaDNS.put("www.prueba.com", "192.168.1.20");
        tablaDNS.put("www.servidor.com", "10.0.0.5");
        tablaDNS.put("www.empresa.com", "172.16.0.15");
    }
}
