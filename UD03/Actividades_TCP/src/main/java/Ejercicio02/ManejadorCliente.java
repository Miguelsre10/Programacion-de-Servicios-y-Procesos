package Ejercicio02;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class ManejadorCliente implements Runnable {
    private final Socket socket;
    private final File carpeta;

    public ManejadorCliente(Socket socket, File carpeta) {
        this.socket = socket;
        this.carpeta = carpeta;
    }

    @Override
    public void run() {
        // Los comandos del cliente son líneas de texto.
        // La salida es un OutputStream porque también enviamos los bytes del fichero.
        try (BufferedReader entrada = new BufferedReader(
                     new InputStreamReader(socket.getInputStream()));
             OutputStream salida = socket.getOutputStream()) {

            String comando;
            // Conexión persistente: se atienden comandos hasta SALIR
            // (readLine() devuelve null si el cliente cierra la conexión)
            while ((comando = entrada.readLine()) != null) {
                comando = comando.trim();

                if (comando.equalsIgnoreCase("SALIR")) {
                    enviarLinea(salida, "FIN");
                    break;
                } else if (comando.equalsIgnoreCase("LIST")) {
                    listar(salida);
                } else if (comando.toUpperCase().startsWith("GET#")) {
                    descargar(salida, comando);
                } else {
                    enviarLinea(salida, "ERROR#COMANDO_NO_VALIDO");
                }
            }
        } catch (IOException e) {
            System.err.println("Conexión finalizada: " + e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException ignorada) {
            }
            System.out.println("Cliente desconectado");
        }
    }

    // LIST -> FILES#fichero1#fichero2#...
    private void listar(OutputStream salida) throws IOException {
        File[] ficheros = carpeta.listFiles(File::isFile);
        StringBuilder respuesta = new StringBuilder("FILES");
        if (ficheros != null) {
            Arrays.sort(ficheros);
            for (File f : ficheros) {
                respuesta.append("#").append(f.getName());
            }
        }
        enviarLinea(salida, respuesta.toString());
    }

    // GET#nombre -> NOT_FOUND  o  FILE#nombre#tamaño seguido de los bytes
    private void descargar(OutputStream salida, String comando) throws IOException {
        String[] partes = comando.split("#", 2);
        String nombre = partes.length == 2 ? partes[1].trim() : "";

        // Seguridad: solo nombres simples (evita "../" para salir de la carpeta)
        if (nombre.isEmpty() || !nombre.equals(new File(nombre).getName())) {
            enviarLinea(salida, "NOT_FOUND");
            return;
        }

        File fichero = new File(carpeta, nombre);
        if (!fichero.isFile()) {
            enviarLinea(salida, "NOT_FOUND");
            return;
        }

        // 1. Cabecera con nombre y tamaño
        enviarLinea(salida, "FILE#" + nombre + "#" + fichero.length());

        // 2. Contenido del fichero por bloques
        try (FileInputStream lector = new FileInputStream(fichero)) {
            byte[] buffer = new byte[4096];
            int leidos;
            while ((leidos = lector.read(buffer)) != -1) {
                salida.write(buffer, 0, leidos);
            }
        }
        salida.flush();
        System.out.println("Enviado: " + nombre + " (" + fichero.length() + " bytes)");
    }

    private void enviarLinea(OutputStream salida, String texto) throws IOException {
        salida.write((texto + "\n").getBytes(StandardCharsets.UTF_8));
        salida.flush();
    }
}
