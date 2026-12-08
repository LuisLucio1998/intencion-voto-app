package com.dotech.intenciondevoto.db.tables;

import androidx.annotation.NonNull;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.util.concurrent.atomic.AtomicLong;

@DatabaseTable(tableName = "ctMunicipio")

public class Municipio {
    public static final String TAG = Municipio.class.getName();
    @DatabaseField(id = true)
    private int id;
    @DatabaseField(columnName = "idestado")
    private int idEstado;
    @DatabaseField()
    private String nombre;

    public Municipio() {

    }

    public Municipio(int id, int idEstado, String nombre) {
        this.id = id;
        this.idEstado = idEstado;
        this.nombre = nombre;
    }

    public int getId() {
        return id;
    }

    public int getIdEstado() {
        return idEstado;
    }

    public String getNombre() {
        return nombre;
    }

    @NonNull
    @Override
    public String toString() {
        return nombre;
    }
}
