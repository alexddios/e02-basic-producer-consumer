package model;

import config.Suceso;
import config.TipoSuceso;

import java.util.ArrayList;
import java.util.List;

public class Bitacora {
    private final List<Suceso> sucesos = new ArrayList<>();
    private final Reloj reloj;

    public Bitacora(Reloj reloj){
        this.reloj = reloj;
    }

    public synchronized void registrar(TipoSuceso tipo, String texto){
        sucesos.add(new Suceso(reloj.getTiempoMs(), tipo,texto));
    }
    public synchronized List<Suceso> getSucesos(){
        return new ArrayList<>(sucesos);
    }
    public synchronized void limpiar(){
        sucesos.clear();
    }
}
