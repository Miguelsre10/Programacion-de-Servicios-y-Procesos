package Ejercicio02;

import java.io.*;
import java.net.Socket;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Scanner;

public class ClienteTCP {
    public static void main(String[] args) {

        String host = "localhost";
        int puerto = 5000;

        try {

            Socket socket = new Socket(host, puerto);

            DataInputStream entrada = new DataInputStream( socket.getInputStream());

            PrintWriter salida = new PrintWriter( socket.getOutputStream(), true);

            Scanner teclado = new Scanner(System.in);

            boolean continuar = true;

            while (continuar) {

                System.out.println("1. Listar ficheros");
                System.out.println("2. Descargar fichero");
                System.out.println("3. Salir");
                System.out.print("Opcion: ");

                String opcion = teclado.nextLine();

                switch (opcion) {

                    case "1":
                        // Solicitar lista de ficheros
                        salida.println("LIST");

                        String respuesta = leerLinea(entrada);

                        System.out.println("\nFicheros disponibles: ");

                        String[] ficheros = respuesta.split("#");
                        if (ficheros[0].equals("FILES")) {

                            //mostramos lo ficheros disponibles
                            for (int i = 1; i < ficheros.length; i++) {
                                System.out.println("- " + ficheros[i]);
                            }

                        } else {
                            System.out.println(respuesta);
                        }

                        break;

                    case "2":

                        System.out.print("Nombre del fichero: ");
                        String nombre = teclado.nextLine();

                        // Solicitar descarga
                        salida.println("GET#" + nombre);

                        String mensaje = leerLinea(entrada);

                        if (mensaje.equals("NOT_FOUND")) {

                            System.out.println("El fichero no existe.");

                        } else if (mensaje.startsWith("FILE#")) {

                            String[] datos = mensaje.split("#", 3);

                            String nombreFichero = datos[1];
                            long longitud = Long.parseLong(datos[2]);

                            // Crear carpeta de descargas
                            Files.createDirectories(Paths.get("descargas"));

                            File fichero = new File(
                                    "descargas",
                                    Paths.get(nombreFichero).getFileName().toString()
                            );

                            // Recibir contenido del fichero
                            try (FileOutputStream fos = new FileOutputStream(fichero)) {

                                byte[] buffer = new byte[4096];

                                long restantes = longitud;

                                while (restantes > 0) {

                                    int cantidad = (int) Math.min(
                                            buffer.length, restantes
                                    );

                                    entrada.readFully(buffer, 0, cantidad);

                                    fos.write(buffer, 0, cantidad);

                                    restantes -= cantidad;
                                }

                            }

                            System.out.println(
                                    "Fichero descargado correctamente: "
                                            + fichero.getPath()
                            );

                        } else {

                            System.out.println("Respuesta del servidor: " + mensaje);

                        }

                        break;

                    case "3":

                        salida.println("SALIR");

                        System.out.println(leerLinea(entrada));

                        continuar = false;

                        break;

                    default:

                        System.out.println("Opcion incorrecta.");

                }
            }


            //cerramos la conexion
            socket.close();
            entrada.close();
            salida.close();
            teclado.close();

        } catch (IOException e) {
            System.out.println("Error de conexion: " + e.getMessage());
        }
    }

    // Leer una linea sin consumir bytes del fichero siguiente
    private static String leerLinea(DataInputStream entrada) throws IOException {

        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        int caracter;

        while ((caracter = entrada.read()) != -1) {

            if (caracter == '\n') {
                break;
            }

            if (caracter != '\r') {
                baos.write(caracter);
            }
        }

        if (caracter == -1 && baos.size() == 0) {
            throw new EOFException("El servidor ha cerrado la conexion.");
        }

        return baos.toString(StandardCharsets.UTF_8);
    }
}
