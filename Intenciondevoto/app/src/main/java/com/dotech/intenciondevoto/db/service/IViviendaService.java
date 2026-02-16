package com.dotech.intenciondevoto.db.service;

import com.dotech.intenciondevoto.db.tables.Vivienda;

import java.util.List;

public interface IViviendaService extends IDBService<Vivienda> {
    List<Vivienda> getViviendasSinSincronizar();
    boolean setViviendaSync(int idVivienda);
    long getNumeroCiudadanos();
    String getIdViviendas();

    boolean addNumPersonas(int viviendaId);
}
