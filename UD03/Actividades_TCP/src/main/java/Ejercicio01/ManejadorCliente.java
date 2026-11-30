package Ejercicio01;

import java.io.*;
import java.net.Socket;

public class ManejadorCliente implements Runnable {

    private final Socket socket;

    public ManejadorCliente(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try{
            //BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            //ambos leen del mismo flujo de datos y puede provocar problemas

            PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);

            DataInputStream dataInputStream = new DataInputStream(socket.getInputStream());

            String mensaje = dataInputStream.readLine();

            salida.println(Procesar(mensaje, dataInputStream));
            socket.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private String Procesar(String mensaje, DataInputStream dataInputStream) {
        String[] m = mensaje.split("#");
        if(m[0].equals("FILE")){


            System.out.println("Procesar");

            String nombreFichero = m[1];
            int longitudFichero = Integer.parseInt(m[2]);

            File fichero = new File ("servidorTCP_archivos/"+nombreFichero);
            //caperta si no existe
            fichero.getParentFile().mkdirs();

            try (FileOutputStream fos = new FileOutputStream(fichero)) {

                System.out.println("en el try");

                byte[] buffer = new byte[4096];
                int bytesLeidos;
                int bytesRestantes = longitudFichero;

                while (bytesRestantes > 0) {

                    int cantidad = Math.min(buffer.length, bytesRestantes);

                    bytesLeidos = dataInputStream.read(buffer, 0, cantidad);

                    if (bytesLeidos == -1) {
                        return "ERROR#FICHERO_INCOMPLETO";
                    }

                    fos.write(buffer, 0, bytesLeidos);

                    bytesRestantes -= bytesLeidos;

                    System.out.println("fileoutput");
                }

                System.out.println("Fichero '" + nombreFichero + "' creado correctamente.");
                return "OK";
            } catch (IOException e) {
                System.out.println("Error al escribir en el fichero: " + e.getMessage());
            }
            return "ERROR#OPERACION_NO_FINALIZADA";
        }
        return "ERROR#FORMATO_INCORRECTO";

    }
}
