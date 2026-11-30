package Actividad02;

import Actividad01.Jugador;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class ServidorUDP {
    public static void main(String[] args) {

        try {
            int numero = 0;
            int total = 200;
            ArrayList<Cliente> listaClientes = new ArrayList<>();

            DatagramSocket socket = new DatagramSocket(5000);

            //Hio que registra los clientes

            Thread receptor = new Thread(() -> {
                try {
                    while (true) {
                        byte[] buffer = new byte[1024];
                        DatagramPacket registro = new DatagramPacket(buffer, buffer.length);

                        //recivimos los datos del cliente
                        socket.receive(registro);
                        String mensaje = new String(
                                registro.getData(),
                                0,
                                registro.getLength(),
                                StandardCharsets.UTF_8
                        );

                        if(mensaje.equals("JOIN")){
                            listaClientes.add(new Cliente(registro.getAddress(), registro.getPort()));
                            //System.out.println("añadidio");
                        }
                    }
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
            receptor.start();

            //Mandamos los frames
            while(numero < total){
                if(listaClientes.size() > 0){
                    //Generamos el frame
                    String frame = "FRAME#" + (++numero);
                    byte[] datosEnvio = frame.getBytes(StandardCharsets.UTF_8);
                    for (Cliente cliente : listaClientes) {
                        DatagramPacket envio = new DatagramPacket(
                                datosEnvio,
                                datosEnvio.length,
                                cliente.getIp(),
                                cliente.getPuerto()
                        );
                        socket.send(envio);
                    }
                }
                Thread.sleep(50);
            }

        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }

    }
}
