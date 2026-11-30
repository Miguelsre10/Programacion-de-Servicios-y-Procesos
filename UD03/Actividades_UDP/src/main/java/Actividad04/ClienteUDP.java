package Actividad04;

import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class ClienteUDP {
    public static final String IP_SERVIDOR = "192.168.0.113";
    public static final int PUERTO_SERVIDOR = 5001;

    public static void main(String[] args) {
        //Random r = new Random();

        Scanner sc = new Scanner(System.in);

        try {
            int opcion;
            String valor_respuesta;
            String id_sensor;
            DatagramSocket socket = new DatagramSocket(5001);


            do {
                System.out.println("\n===== MENU PRINCIPAL =====");
                System.out.println("1. Último valor");
                System.out.println("2. Media");
                System.out.println("3. Minima");
                System.out.println("4. Maxima");
                System.out.println("0. Cerrar");
                System.out.print("Selecciona una opcion: ");

                opcion = sc.nextInt();
                sc.nextLine();

                switch (opcion) {
                    case 0:
                        System.out.println("Cerrando aplicacion");
                        break;

                    case 1:
                        id_sensor = getID(sc);
                        valor_respuesta = getValue("STATUS#" + id_sensor , socket);
                        System.out.println("Sensor " + id_sensor);
                        System.out.println("Ultimo registro: " + valor_respuesta.split("#")[1]);
                        break;

                    case 2:
                        id_sensor = getID(sc);
                        valor_respuesta = getValue("STATUS#" + id_sensor , socket);
                        System.out.println("Sensor " + id_sensor);
                        System.out.println("Media: " + valor_respuesta.split("#")[1]);
                        break;

                    case 3:
                        id_sensor = getID(sc);
                        valor_respuesta = getValue("STATUS#" + id_sensor , socket);
                        System.out.println("Sensor " + id_sensor);
                        System.out.println("Minima: " + valor_respuesta.split("#")[1]);
                        break;

                    case 4:
                        id_sensor = getID(sc);
                        valor_respuesta = getValue("STATUS#" + id_sensor , socket);
                        System.out.println("Sensor " + id_sensor);
                        System.out.println("Maxima: " + valor_respuesta.split("#")[1]);
                        break;

                    default:
                        System.out.println("Opcion no valida. Intentalo de nuevo.");
                }

            } while (opcion != 0);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        sc.close();
    }

    private static String getValue(String query, DatagramSocket socket) throws IOException {

        //enviamos peticion al servidor
        byte[] envio = query.getBytes(StandardCharsets.UTF_8);
        DatagramPacket paquete_envio = new DatagramPacket(
                envio,
                envio.length,
                InetAddress.getByName(IP_SERVIDOR),
                PUERTO_SERVIDOR
        );
        socket.send(paquete_envio);

        //recogemos valor del servidor
        byte[] respuesta = query.getBytes(StandardCharsets.UTF_8);
        DatagramPacket paquete_respuesta = new DatagramPacket(
                respuesta,
                respuesta.length
        );

        socket.receive(paquete_respuesta);

        String mensaje = new String(paquete_respuesta.getData(), 0, paquete_respuesta.getLength(), StandardCharsets.UTF_8);
        return mensaje;
    }

    // pedimos al usuario el id del sensor del que queremos recibir datos
    private static String getID(Scanner sc) throws UnknownHostException {
        System.out.print("Introduce el Id del sensor: ");
        int id  = sc.nextInt();
        sc.nextLine();
        return ""+id;
    }
}
