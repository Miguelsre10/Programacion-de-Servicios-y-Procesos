package Ejercicio05;

import java.net.Socket;

public class ManejadorCliente implements Runnable{

    GestorReservas gestorReservas;

    public ManejadorCliente(Socket cliente, GestorReservas gestorReservas){
        this.gestorReservas = gestorReservas;
    }

    @Override
    public void run() {

    }
}
