package Actividad02;

import java.net.InetAddress;

public class Cliente {
    InetAddress ip;
    int puerto;

    public Cliente(InetAddress ip, int puerto) {
        this.ip = ip;
        this.puerto = puerto;
    }

    public InetAddress getIp() {
        return ip;
    }

    public int getPuerto() {
        return puerto;
    }
}
