package com.dotech.intenciondevoto.db.service;

import com.dotech.intenciondevoto.db.tables.Ciudadano;
import com.dotech.intenciondevoto.db.tables.Parametros;

public interface IParametrosService extends  IDBService<Parametros>{
    Parametros getByKey(String key);
    int getYear();
    boolean checkAppEnabled();
}
