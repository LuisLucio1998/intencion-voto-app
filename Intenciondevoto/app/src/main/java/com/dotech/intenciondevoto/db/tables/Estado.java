package com.dotech.intenciondevoto.db.tables;

import android.util.Log;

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
    public static List<Estado> resulsetToEstado(ResultSet resultSet) {
        ResulSetMapping<Estado> mapping = new ResulSetMapping<>();
        Estado estado = new Estado();
        try {
            if(!resultSet.isBeforeFirst()) {
                return new ArrayList<>();
            }
        } catch (SQLException e) {
            Log.d(TAG, "resulsetToEstado: ",e);
            return null;
        }
        List<Estado> estadoList = mapping.resulsetConvert(estado,resultSet);
        if(estadoList == null || estadoList.isEmpty()) {
            return null;
        }
        return estadoList;
    }
}
