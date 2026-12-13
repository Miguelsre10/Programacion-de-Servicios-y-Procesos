package Ejercicio04;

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
             Scanner teclado = new Scanner(System.in)) {

            System.out.println("Adivina el número secreto (entre 1 y 100)");

            int intentos = 0;
            boolean acertado = false;

            while (!acertado) {
                System.out.print("Intento: ");
                String texto = teclado.nextLine().trim();

                // Validación local: solo enviamos números enteros
                if (!texto.matches("\\d+")) {
                    System.out.println("Introduce un número entero.");
                    continue;
                }

                // Protocolo: INTENTO#numero
                salida.println("INTENTO#" + texto);
                intentos++;

                // Esperamos la respuesta del servidor
                String respuesta = entrada.readLine();
                if (respuesta == null) {
                    System.out.println("El servidor ha cerrado la conexión.");
                    break;
                }

                switch (respuesta) {
                    case "MAYOR":
                        System.out.println("El número secreto es MAYOR.");
                        break;
                    case "MENOR":
                        System.out.println("El número secreto es MENOR.");
                        break;
                    case "CORRECTO":
                        System.out.println("¡CORRECTO! Lo has adivinado en " + intentos + " intentos.");
                        acertado = true;
                        break;
                    default:
                        System.out.println("Servidor: " + respuesta);
                }
            }

        } catch (IOException e) {
            System.err.println("Error de conexión: " + e.getMessage());
        }
    }
}
