package com.dotech.intenciondevoto.db.tables;

import android.util.Log;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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
}
