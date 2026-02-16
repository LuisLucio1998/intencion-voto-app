package com.dotech.intenciondevoto.db.tables;

import android.util.Log;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@DatabaseTable(tableName = "ctMunicipio")

public class Municipio {
    public static final String TAG = Municipio.class.getName();
    @DatabaseField(id = true)
    private int id;
    @DatabaseField()
    private int idEstado;
    @DatabaseField()
    private String nombre;

    public static List<Municipio> resulsetToMunicipio(ResultSet resultSet) {
        ResulSetMapping<Municipio> mapping = new ResulSetMapping<>();
        Municipio municipio = new Municipio();
        try {
            if(!resultSet.isBeforeFirst()) {
                return new ArrayList<>();
            }
        } catch (SQLException e) {
            Log.d(TAG, "resulsetToMunicipio: ",e);
            return null;
        }
        List<Municipio> municipioList = mapping.resulsetConvert(municipio,resultSet);
        if(municipioList == null || municipioList.isEmpty()) {
            return null;
        }
        return municipioList;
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
}
