package Ejercicio05;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class ClienteTCP {
    public static void main(String[] args) {
        String host = "localhost"; // cambia por la IP del servidor si está en otro equipo
        int puerto = 5001;

        try (Socket socket = new Socket(host, puerto);
             BufferedReader entrada = new BufferedReader(
                     new InputStreamReader(socket.getInputStream()));
             PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);
             Scanner sc = new Scanner(System.in)) {

            boolean continuar = true;
            String mensaje;

            // ================= MODO 1: TEXTO LIBRE (activo) =================
            // Comandos: LISTAR | RESERVAR#A3 | CANCELAR#A3 | SALIR
            System.out.println("Comandos: LISTAR | RESERVAR#plaza | CANCELAR#plaza | SALIR");
            while (continuar) {
                System.out.print("> ");
                mensaje = sc.nextLine().trim();

                // Se envía siempre, también SALIR
                salida.println(mensaje);

                String respuesta = entrada.readLine();
                if (respuesta == null) {
                    System.out.println("El servidor ha cerrado la conexión.");
                    break;
                }
                System.out.println("Servidor: " + respuesta);

                if (mensaje.equalsIgnoreCase("SALIR")) {
                    continuar = false;
                }
            }

            // ================= MODO 2: MENÚ (comentado) =================
            // Para usarlo: comenta el bloque del MODO 1 y quita los comentarios de este.
            /*
            while (continuar) {
                System.out.println();
                System.out.println("---- RESERVA DE PLAZAS ----");
                System.out.println("1. Listar plazas");
                System.out.println("2. Reservar plaza");
                System.out.println("3. Cancelar reserva");
                System.out.println("4. Salir");
                System.out.print("Opción: ");

                String comando;
                switch (sc.nextLine().trim()) {
                    case "1":
                        comando = "LISTAR";
                        break;
                    case "2":
                        System.out.print("Plaza a reservar (A1-A10): ");
                        comando = "RESERVAR#" + sc.nextLine().trim();
                        break;
                    case "3":
                        System.out.print("Plaza a cancelar (A1-A10): ");
                        comando = "CANCELAR#" + sc.nextLine().trim();
                        break;
                    case "4":
                        comando = "SALIR";
                        break;
                    default:
                        System.out.println("Opción incorrecta.");
                        continue;
                }

                salida.println(comando);
                String respuesta = entrada.readLine();
                if (respuesta == null) {
                    System.out.println("El servidor ha cerrado la conexión.");
                    break;
                }

                if (respuesta.startsWith("PLAZAS")) {
                    mostrarPlazas(respuesta);
                } else {
                    System.out.println("Servidor: " + respuesta);
                }

                if (comando.equals("SALIR")) {
                    continuar = false;
                }
            }
            */

        } catch (IOException e) {
            System.err.println("Error de conexión: " + e.getMessage());
        }
    }

    // Solo la usa el MODO 2 (menú): PLAZAS#A1:LIBRE#A2:RESERVADA#... -> una plaza por línea
    private static void mostrarPlazas(String respuesta) {
        String[] partes = respuesta.split("#");
        for (int i = 1; i < partes.length; i++) {
            System.out.println("  " + partes[i].replace(":", " -> "));
        }
    }
}