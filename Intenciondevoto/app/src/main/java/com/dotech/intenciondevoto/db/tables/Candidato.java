package com.dotech.intenciondevoto.db.tables;

import android.util.Log;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@DatabaseTable(tableName = "ctCandidatos")

public class Candidato {
    public static final String TAG = Candidato.class.getName();
    @DatabaseField(id = true)
    private int idcandidato;
    @DatabaseField()
    private int year;
    @DatabaseField()
    private String nombre;
    @DatabaseField(columnName = "idpartido")
    private int idPartido;
    @DatabaseField(columnName = "idmunicipio")
    private int idMunicipio;
    @DatabaseField(columnName = "idestado")
    private int idEstado;
    @DatabaseField(columnName = "idcargo")
    private int idCargo;

    @DatabaseField()
    private int distrito;

    public int getIdCandidato() {
        return idcandidato;
    }

    public int getYear() {
        return year;
    }

    public String getNombre() {
        return nombre;
    }

    public int getIdPartido() {
        return idPartido;
    }

    public int getIdMunicipio() {
        return idMunicipio;
    }

    public int getIdEstado() {
        return idEstado;
    }

    public int getIdCargo() {
        return idCargo;
    }

    public int getDistrito() {
        return distrito;
    }
}
