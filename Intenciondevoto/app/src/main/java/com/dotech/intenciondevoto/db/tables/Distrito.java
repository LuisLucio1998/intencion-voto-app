package com.dotech.intenciondevoto.db.tables;

import android.util.Log;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@DatabaseTable(tableName = "ctDistrito")

public class Distrito {
    public static final String TAG = Distrito.class.getName();
    @DatabaseField(id = true)
    private int id;
    @DatabaseField()
    private int idestado;
    @DatabaseField()
    private int numero;

    public int getId() {
        return id;
    }

    public int getIdestado() {
        return idestado;
    }

    public int getNumero() {
        return numero;
    }

    public static List<Distrito> resulsetToDistrito(ResultSet resultSet) {
        ResulSetMapping<Distrito> mapping = new ResulSetMapping<>();
        Distrito distrito = new Distrito();
        try {
            if(!resultSet.isBeforeFirst()) {
                return new ArrayList<>();
            }
        } catch (SQLException e) {
            Log.d(TAG, "resulsetToDistrito: ",e);
            return null;
        }
        List<Distrito> distritoList = mapping.resulsetConvert(distrito,resultSet);
        if(distritoList == null || distritoList.isEmpty()) {
            return null;
        }
        return distritoList;
    }
}
