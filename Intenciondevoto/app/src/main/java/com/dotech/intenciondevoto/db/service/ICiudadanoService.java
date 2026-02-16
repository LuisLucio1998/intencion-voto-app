package com.dotech.intenciondevoto.db.service;

import com.dotech.intenciondevoto.db.tables.Ciudadano;

import java.util.List;

public interface ICiudadanoService extends  IDBService<Ciudadano> {
    List<Ciudadano> getCiudadanosByIdVivienda(int idVivienda);
    String getIdCiudadanos();
}
