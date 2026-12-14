package Actividad04;

import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class ClienteUDP {
    // CAMBIO: localhost para probar primero en local (antes 192.168.0.113)
    public static final String IP_SERVIDOR = "localhost";
    public static final int PUERTO_SERVIDOR = 5001;
    // CAMBIO: tiempo máximo de espera de una respuesta
    public static final int TIMEOUT_MS = 3000;

    public static void main(String[] args) {
        // CAMBIO: puerto automático (antes 5001, que es el del servidor)
        try (DatagramSocket socket = new DatagramSocket();
             Scanner sc = new Scanner(System.in)) {

            InetAddress servidor = InetAddress.getByName(IP_SERVIDOR);
            // CAMBIO: el cliente ya no se queda bloqueado si no hay respuesta
            socket.setSoTimeout(TIMEOUT_MS);
            String opcion;

            do {
                System.out.println("\n===== MENU PRINCIPAL =====");
                System.out.println("1. Último valor");
                System.out.println("2. Media");
                System.out.println("3. Mínima");
                System.out.println("4. Máxima");
                System.out.println("0. Cerrar");
                System.out.print("Selecciona una opción: ");

                // CAMBIO: se lee como texto para que una letra no rompa el programa
                opcion = sc.nextLine().trim();

                switch (opcion) {
                    case "0":
                        System.out.println("Cerrando aplicación");
                        break;
                    case "1":
                        // CAMBIO: cada opción envía su comando (antes todas enviaban STATUS)
                        // y el código repetido está en consultar()
                        consultar("STATUS", "Último registro", sc, socket, servidor);
                        break;
                    case "2":
                        consultar("MED", "Media", sc, socket, servidor);
                        break;
                    case "3":
                        consultar("MIN", "Mínima", sc, socket, servidor);
                        break;
                    case "4":
                        consultar("MAX", "Máxima", sc, socket, servidor);
                        break;
                    default:
                        System.out.println("Opción no válida. Inténtalo de nuevo.");
                }
            } while (!opcion.equals("0"));

        } catch (IOException e) {
            System.err.println("Error en el cliente: " + e.getMessage());
        }
    }

    private static void consultar(String comando, String etiqueta, Scanner sc,
                                  DatagramSocket socket, InetAddress servidor) throws IOException {
        System.out.print("Introduce el ID del sensor: ");
        // CAMBIO: el ID es texto, así admite valores como SENSOR2
        String id = sc.nextLine().trim();

        byte[] envio = (comando + "#" + id).getBytes(StandardCharsets.UTF_8);
        socket.send(new DatagramPacket(envio, envio.length, servidor, PUERTO_SERVIDOR));

        // CAMBIO: buffer de 1024 bytes (antes tenía el tamaño de la consulta
        // y la respuesta podía llegar cortada)
        byte[] buffer = new byte[1024];
        DatagramPacket respuesta = new DatagramPacket(buffer, buffer.length);
        try {
            // CAMBIO: se avisa si el servidor no responde a tiempo
            socket.receive(respuesta);
        } catch (SocketTimeoutException e) {
            System.out.println("El servidor no responde");
            return;
        }

        String mensaje = new String(respuesta.getData(), 0, respuesta.getLength(),
                StandardCharsets.UTF_8);
        String[] partes = mensaje.split("#");

        // CAMBIO: se comprueba la respuesta antes de usar partes[1]
        if (partes.length == 2 && partes[0].equals("VAL")) {
            System.out.println("Sensor " + id);
            System.out.println(etiqueta + ": " + partes[1]);
        } else {
            System.out.println("Respuesta del servidor: " + mensaje);
        }
    }
}