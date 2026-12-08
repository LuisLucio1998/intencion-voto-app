package com.dotech.intenciondevoto.db.tables;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

@DatabaseTable(tableName = "ctPartido")

public class Partido {
    public static final String TAG = Partido.class.getName();
    @DatabaseField(id = true)
    private int id;
    @DatabaseField()
    private String siglas;
    @DatabaseField()
    private String nombre;

    public int getId() {
        return id;
    }

    public String getSiglas() {
        return siglas;
    }

    public String getNombre() {
        return nombre;
    }
}
