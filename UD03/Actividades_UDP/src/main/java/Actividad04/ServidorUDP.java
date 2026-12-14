package Actividad04;

import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Locale;

public class ServidorUDP {
    public static final int PUERTO = 5001;
    // 24 horas de medidas tomadas cada 2 segundos
    public static final int MAX_VALORES = 43_200;

    // Compartido entre hilos: solo se usa desde métodos synchronized
    private static final HashMap<String, ArrayDeque<Double>> medidas = new HashMap<>();

    public static void main(String[] args) {
        try (DatagramSocket socket = new DatagramSocket(PUERTO)) {
            System.out.println("Servidor de sensores escuchando en el puerto " + PUERTO);

            while (true) {
                byte[] buffer = new byte[1024];
                DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);
                socket.receive(paquete);

                new Thread(() -> atender(socket, paquete)).start();
            }
        } catch (IOException e) {
            System.err.println("Error en el servidor: " + e.getMessage());
        }
    }

    private static void atender(DatagramSocket socket, DatagramPacket paquete) {
        String mensaje = new String(paquete.getData(), 0, paquete.getLength(),
                StandardCharsets.UTF_8);
        String respuesta = procesar(mensaje);
        System.out.println(mensaje + " -> " + respuesta);

        byte[] datos = respuesta.getBytes(StandardCharsets.UTF_8);
        try {
            socket.send(new DatagramPacket(datos, datos.length,
                    paquete.getAddress(), paquete.getPort()));
        } catch (IOException e) {
            System.err.println("No se pudo responder: " + e.getMessage());
        }
    }

    private static String procesar(String mensaje) {
        String[] partes = mensaje.split("#");
        if (partes.length < 2 || partes[1].isBlank()) {
            return "ERROR#FORMATO_INCORRECTO";
        }
        String comando = partes[0];
        String id = partes[1];

        if (comando.equals("TEMP")) {
            if (partes.length != 3) {
                return "ERROR#FORMATO_INCORRECTO";
            }
            try {
                double valor = Double.parseDouble(partes[2]);
                if (!Double.isFinite(valor)) {
                    return "ERROR#VALOR_NO_VALIDO";
                }
                guardar(id, valor);
                return "OK";
            } catch (NumberFormatException e) {
                return "ERROR#VALOR_NO_VALIDO";
            }
        }

        if (partes.length != 2) {
            return "ERROR#FORMATO_INCORRECTO";
        }
        return consultar(comando, id);
    }

    private static synchronized void guardar(String id, double valor) {
        ArrayDeque<Double> valores = medidas.computeIfAbsent(id, k -> new ArrayDeque<>());
        if (valores.size() == MAX_VALORES) {
            valores.removeFirst(); // se descarta la medida más antigua
        }
        valores.addLast(valor);
    }

    private static synchronized String consultar(String comando, String id) {
        ArrayDeque<Double> valores = medidas.get(id);
        if (valores == null) {
            return "ERROR#SENSOR_NO_EXISTE";
        }

        double resultado;
        switch (comando) {
            case "STATUS":
                resultado = valores.getLast();
                break;
            case "MAX":
                resultado = valores.stream().mapToDouble(Double::doubleValue).max().getAsDouble();
                break;
            case "MIN":
                resultado = valores.stream().mapToDouble(Double::doubleValue).min().getAsDouble();
                break;
            case "MED":
                resultado = valores.stream().mapToDouble(Double::doubleValue).average().getAsDouble();
                break;
            default:
                return "ERROR#OPERACION_NO_VALIDA";
        }
        return "VAL#" + String.format(Locale.US, "%.2f", resultado);
    }
}
