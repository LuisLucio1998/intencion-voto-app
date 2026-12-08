package com.dotech.intenciondevoto.db.tables;

import androidx.annotation.NonNull;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

@DatabaseTable(tableName = "ctEstado")

public class Estado {
    public static final String TAG = Estado.class.getName();
    @DatabaseField(id = true)
    private int id;
    @DatabaseField()
    private String nombre;

    @DatabaseField()
    private String clave;

    public Estado() {
    }

    public Estado(int id, String nombre, String clave) {
        this.id = id;
        this.nombre = nombre;
        this.clave = clave;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getClave() {
        return clave;
    }

    @NonNull
    @Override
    public String toString() {
        return nombre;
    }
}
