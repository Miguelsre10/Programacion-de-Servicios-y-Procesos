package Ejercicio02_TCP;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;

public class HiloClienteTareas implements Runnable {

    ArrayList<String> listaTareas;
    Socket socket;
    public HiloClienteTareas(ArrayList<String> listaTareas, Socket cliente) {
        this.listaTareas = listaTareas;
        this.socket = cliente;
    }

    @Override
    public void run() {

        try {
            BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);

            String comando;

            //controla el cierre de la conxion del lado del cliente
            while ((comando = entrada.readLine()) != null) {
                if (comando.trim().equalsIgnoreCase("EXIT")) {
                    salida.println("Se ha cerrado la conexion");
                    break;
                }
                salida.println(procesar(comando));
            }

            socket.close();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private String procesar(String comando) {
        String[] partes = comando.trim().split("#");
        String operacion = partes[0].toUpperCase();

        switch (operacion) {
            case "LIST":
                return listar();

            case "ADD":
                return anadir(partes[1]);

            case "DELETE":
                return borrar(partes[1]);

            default:
                return "ERROR";
        }
    }

    private synchronized String borrar(String tarea) {
        try {
            int indice = Integer.parseInt(tarea);
            listaTareas.remove(indice-1);
            return "OK";
        } catch (Exception e) {
            return "ERROR";
        }
    }

    private synchronized String anadir(String tarea) {
        if(listaTareas.add(tarea)) {
            return "OK";
        }
        else {
            return "ERROR";
        }
    }

    private synchronized String listar() {
        int i = 0;
        String lista = "";
        for(String tarea : listaTareas) {
            lista += (++i) + "#" + tarea +"\n";
        }
        lista += "END";
        return lista;
    }
}
