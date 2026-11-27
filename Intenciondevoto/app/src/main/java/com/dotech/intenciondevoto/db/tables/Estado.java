package com.dotech.intenciondevoto.db.tables;

import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.JsonIOException;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@DatabaseTable(tableName = "ctEstado")

public class Estado {
    public static final String TAG = Estado.class.getName();
    @DatabaseField(id = true)
    private int id;
    @DatabaseField()
    private String nombre;

    @DatabaseField()
    private String clave;


    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getClave() {
        return clave;
    }
}
