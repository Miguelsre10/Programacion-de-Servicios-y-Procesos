package Ejercicio05;

import java.util.HashSet;
import java.util.Set;

/**
 * Almacena las plazas reservadas. Es independiente de la red y será compartido
 * por todos los ManejadorCliente, por eso todos sus métodos son synchronized.
 */
public class GestorReservas {
    public static final int TOTAL_PLAZAS = 10; // A1 ... A10

    private final Set<String> reservadas = new HashSet<>();

    // Una plaza es válida si es A1, A2, ..., A10
    public static boolean plazaValida(String plaza) {
        return plaza != null && plaza.matches("A([1-9]|10)");
    }

    // Comprobar si está libre y reservarla es UNA sola operación (sin condición de carrera)
    public synchronized boolean reservar(String plaza) {
        if (reservadas.contains(plaza)) {
            return false; // ya ocupada
        }
        reservadas.add(plaza);
        return true;
    }

    // Devuelve false si la plaza no estaba reservada
    public synchronized boolean cancelar(String plaza) {
        return reservadas.remove(plaza);
    }

    // Una sola línea: PLAZAS#A1:LIBRE#A2:RESERVADA#...
    public synchronized String listar() {
        StringBuilder sb = new StringBuilder("PLAZAS");
        for (int i = 1; i <= TOTAL_PLAZAS; i++) {
            String plaza = "A" + i;
            sb.append("#").append(plaza).append(":")
                    .append(reservadas.contains(plaza) ? "RESERVADA" : "LIBRE");
        }
        return sb.toString();
    }
}