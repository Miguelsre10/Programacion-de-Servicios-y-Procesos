package Ejercicio05;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class GestorReservas {

    private ArrayList<String> plazas;
    private HashMap<String, Boolean> lista_plazas;

    public GestorReservas(){
        this.plazas = new ArrayList<>();
        this.lista_plazas = new HashMap<>(Map.of(
                "A01",false,
                "A02",false,
                "A03",false,
                "A04",false,
                "A05",false,
                "A06",false,
                "A07",false,
                "A08",false,
                "A09",false,
                "A10",false
        ));
    }


    public synchronized boolean reservar(String plaza){
        //comprobar si esta ocupada
        if(plazas.contains(plaza)) {
            return false;
        }
        //si esta libre, la añadimos
        else{
            plazas.add(plaza);
            return true;
        }
    }

    public synchronized boolean cancelar(String plaza){
        //borramos si existe
        return plazas.remove(plaza);
    }

    public synchronized String listar(){
        StringBuilder lista = new StringBuilder();
        for (int i = 1; i<11; i++){
            lista.append("A"+i+": ");
            if(plazas.contains("A"+i)){
                lista.append("Reservada");
            }
            else {
                lista.append("Libre");
            }
        }
        return lista.toString();
    }



/*
    public synchronized boolean reservar(String plaza){
        //comprobar si esta ocupada
        if( lista_plazas.containsKey(plaza) ){
            if(lista_plazas.get(plaza) == true){
                return false;
            }
            else {
                lista_plazas.put(plaza, true);
                return true;
            }
        }
    }

    public synchronized boolean cancelar(String plaza){
        //borramos si existe
        return plazas.remove(plaza);
    }

    public synchronized String listar(){
        StringBuilder lista = new StringBuilder();
        for (String p : plazas){
            lista.append(p)
                    .append("\n");
        }
        return lista.toString();



 */
}
