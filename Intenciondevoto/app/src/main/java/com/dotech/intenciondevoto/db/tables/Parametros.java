package com.dotech.intenciondevoto.db.tables;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

@DatabaseTable(tableName = "ctParametros")

public class Parametros {
    public static final String TAG = Parametros.class.getName();
    @DatabaseField(id = true, columnName = "idparametro")
    private int idParametro;
    @DatabaseField()
    private String descripcion;
    @DatabaseField()
    private String key;
    @DatabaseField()
    private String valor;

    public int getIdParametro() {
        return idParametro;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getKey() {
        return key;
    }

    public String getValor() {
        return valor;
    }
}
