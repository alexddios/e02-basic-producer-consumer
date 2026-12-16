package model;

import config.*;

import java.util.List;

public interface IModel {
    void iniciar(Config config);
    void reanudar();
    void detener();
    void pausar();
    int getContadorProd();
    int getContadorCon();
    int getStock();
    Estado getEstado();
    List<ResourceInfo> getResources();
    List<HiloInfo> getHilos();
    int getTiempoMs();
    List<Suceso> getSucesos();
}
