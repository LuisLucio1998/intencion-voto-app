package com.dotech.intenciondevoto.db.tables;

import android.util.Log;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@DatabaseTable(tableName = "ctParametros")

public class Parametros {
    public static final String TAG = Parametros.class.getName();
    @DatabaseField(id = true)
    private int idparametro;
    @DatabaseField()
    private String descripcion;
    @DatabaseField()
    private String key;
    @DatabaseField()
    private String valor;

    public int getIdParametro() {
        return idparametro;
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

    public static List<Parametros> resulsetToParametros(ResultSet resultSet) {
        ResulSetMapping<Parametros> mapping = new ResulSetMapping<>();
        Parametros parametros = new Parametros();
        try {
            if(!resultSet.isBeforeFirst()) {
                return new ArrayList<>();
            }
        } catch (SQLException e) {
            Log.d(TAG, "resulsetToParametros: ",e);
            return null;
        }
        List<Parametros> parametrosList = mapping.resulsetConvert(parametros,resultSet);
        if(parametrosList == null || parametrosList.isEmpty()) {
            return null;
        }
        return parametrosList;
    }
}
