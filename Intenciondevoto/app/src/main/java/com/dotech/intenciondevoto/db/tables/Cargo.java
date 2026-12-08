package com.dotech.intenciondevoto.db.tables;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

@DatabaseTable(tableName = "ctCargo")

public class Cargo {
    public static final String TAG = Cargo.class.getName();
    @DatabaseField(id = true)
    private int id;
    @DatabaseField()
    private String descripcion;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
