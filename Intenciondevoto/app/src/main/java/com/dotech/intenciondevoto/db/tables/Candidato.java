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
    @DatabaseField()
    private int idpartido;
    @DatabaseField()
    private int idmunicipio;
    @DatabaseField()
    private int idestado;
    @DatabaseField()
    private int idcargo;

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
        return idpartido;
    }

    public int getIdMunicipio() {
        return idmunicipio;
    }

    public int getIdEstado() {
        return idestado;
    }

    public int getIdCargo() {
        return idcargo;
    }

    public int getDistrito() {
        return distrito;
    }

    public static List<Candidato> resulsetToCandidato(ResultSet resultSet) {
        ResulSetMapping<Candidato> mapping = new ResulSetMapping<>();
        Candidato candidato = new Candidato();
        try {
            if (!resultSet.isBeforeFirst()) {
                return new ArrayList<>();
            }
        } catch (SQLException e) {
            Log.d(TAG, "resulsetToCandidato: ", e);
            return null;
        }
        List<Candidato> candidatoList = mapping.resulsetConvert(candidato, resultSet);
        if (candidatoList == null || candidatoList.isEmpty()) {
            return null;
        }
        return candidatoList;
    }
}
