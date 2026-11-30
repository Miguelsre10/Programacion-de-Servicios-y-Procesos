
package Ejercicio01;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class ClienteTCP {

    public static void main(String[] args) throws IOException {

        // Scanner para leer datos por teclado
        Scanner teclado = new Scanner(System.in);

        // Pedimos la ruta del fichero
        System.out.print("Introduce la ruta del fichero: ");
        String ruta = teclado.nextLine();

        // Creamos objeto File
        File fichero = new File(ruta);

        // Comprobamos que existe
        if (!fichero.exists() || !fichero.isFile()) {
            System.out.println("El fichero no existe.");
            return;
        }

        // Conectamos con el servidor
        try (Socket socket = new Socket("localhost", 5000)) {

            // Flujo para enviar texto
            PrintWriter salida = new PrintWriter( socket.getOutputStream(), true);

            // Flujo para enviar bytes
            OutputStream datosSalida = socket.getOutputStream();

            // Flujo para recibir respuesta
            BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            // Enviamos cabecera con nombre y longitud
            String mensaje = "FILE#" + fichero.getName() + "#" + fichero.length();

            salida.println(mensaje);

            // Enviamos contenido del fichero
            try (FileInputStream archivo = new FileInputStream(fichero)) {

                byte[] buffer = new byte[4096];

                int bytesLeidos;

                while ((bytesLeidos = archivo.read(buffer)) != -1) {

                    datosSalida.write(buffer, 0, bytesLeidos);
                }
            }

            // Enviamos los datos pendientes
            datosSalida.flush();

            System.out.println("Fichero enviado. Esperando respuesta...");

            // Recibimos confirmación del servidor
            String respuesta = entrada.readLine();

            System.out.println("Respuesta del servidor: " + respuesta);

        } catch (Exception e) {

            System.err.println("Error: " + e.getMessage());
        }
    }
}
