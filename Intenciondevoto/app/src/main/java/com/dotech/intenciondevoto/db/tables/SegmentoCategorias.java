package com.dotech.intenciondevoto.db.tables;

import androidx.annotation.NonNull;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

@DatabaseTable(tableName = "ctSegmentoCategorias")

public class SegmentoCategorias {
    public static final String TAG = SegmentoCategorias.class.getName();
    @DatabaseField(id = true)
    private int id;
    @DatabaseField()
    private String descripcion;
    @DatabaseField()
    private int year;

    public int getId() {
        return id;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public int getYear() {
        return year;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public void setYear(int year) {
        this.year = year;
    }

    @NonNull
    @Override
    public String toString() {
        return descripcion;
    }
}
