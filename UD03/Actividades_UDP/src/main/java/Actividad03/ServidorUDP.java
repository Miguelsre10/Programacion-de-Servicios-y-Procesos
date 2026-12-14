package Actividad03;

import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;

public class ServidorUDP {
    public static final int PUERTO = 5001;

    public static void main(String[] args) {
        // Se rellena antes de crear los hilos y después solo se lee
        HashMap<String, String> tablaDNS = new HashMap<>();
        llenarTablaDNS(tablaDNS);

        try (DatagramSocket socket = new DatagramSocket(PUERTO)) {
            System.out.println("Servidor DNS escuchando en el puerto " + PUERTO);

            while (true) {
                // Buffer y paquete nuevos en cada vuelta: cada hilo tiene los suyos
                byte[] buffer = new byte[1024];
                DatagramPacket consulta = new DatagramPacket(buffer, buffer.length);
                socket.receive(consulta);

                new Thread(() -> atenderConsulta(socket, consulta, tablaDNS)).start();
            }
        } catch (IOException e) {
            System.err.println("Error en el servidor: " + e.getMessage());
        }
    }

    private static void atenderConsulta(DatagramSocket socket, DatagramPacket consulta,
                                        HashMap<String, String> tablaDNS) {
        String mensaje = new String(consulta.getData(), 0, consulta.getLength(),
                StandardCharsets.UTF_8);
        System.out.println("Recibido de " + consulta.getAddress().getHostAddress()
                + ":" + consulta.getPort() + " -> " + mensaje);

        String respuesta = procesar(mensaje, tablaDNS);

        byte[] datos = respuesta.getBytes(StandardCharsets.UTF_8);
        // Se responde a la IP y al puerto de quien ha enviado la consulta
        DatagramPacket envio = new DatagramPacket(datos, datos.length,
                consulta.getAddress(), consulta.getPort());
        try {
            socket.send(envio);
            System.out.println("Enviado -> " + respuesta);
        } catch (IOException e) {
            System.err.println("No se pudo responder: " + e.getMessage());
        }
    }

    private static String procesar(String mensaje, HashMap<String, String> tablaDNS) {
        String[] partes = mensaje.split("#");
        if (partes.length != 2 || !partes[0].equals("RESOLVE")) {
            return "ERROR#FORMATO_INCORRECTO";
        }

        // Los nombres de dominio no distinguen mayúsculas de minúsculas
        String dominio = partes[1].trim().toLowerCase(Locale.ROOT);
        String ip = tablaDNS.get(dominio);

        return (ip != null) ? "IP#" + ip : "NOT_FOUND";
    }

    private static void llenarTablaDNS(HashMap<String, String> tablaDNS) {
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