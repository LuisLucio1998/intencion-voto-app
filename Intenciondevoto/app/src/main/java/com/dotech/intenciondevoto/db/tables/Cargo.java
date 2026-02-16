package com.dotech.intenciondevoto.db.tables;

import android.util.Log;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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

    public static List<Cargo> resulsetToCargo(ResultSet resultSet) {
        ResulSetMapping<Cargo> mapping = new ResulSetMapping<>();
        Cargo cargo = new Cargo();
        try {
            if(!resultSet.isBeforeFirst()) {
                return new ArrayList<>();
            }
        } catch (SQLException e) {
            Log.d(TAG, "resulsetToCargo: ",e);
            return null;
        }
        List<Cargo> cargoList = mapping.resulsetConvert(cargo,resultSet);
        if(cargoList == null || cargoList.isEmpty()) {
            return null;
        }
        return cargoList;
    }
}
