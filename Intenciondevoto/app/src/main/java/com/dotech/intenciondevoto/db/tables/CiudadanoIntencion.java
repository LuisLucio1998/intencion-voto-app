package com.dotech.intenciondevoto.db.tables;

import android.util.Log;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@DatabaseTable(tableName = "tbCiudadanoIntencion")

public class CiudadanoIntencion {
    public static final String TAG = CiudadanoIntencion.class.getName();
    @DatabaseField(id = true)
    private int id;
    @DatabaseField()
    private int idciudadano;

    @DatabaseField()
    private int idcargo;
    @DatabaseField()
    private String intencionvoto;
    @DatabaseField()
    private int idcandidato;

    // no existen en la tabla de base de datos pero se agregaron para no tener que hacer join a cada rato por el nombre y cargo
    @DatabaseField()
    private String nombrecargo;

    @DatabaseField()
    private String nombrecandidato;
    @DatabaseField()
    private String promovido;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdCiudadano() {
        return idciudadano;
    }

    public void setIdCiudadano(int idCiudadano) {
        this.idciudadano = idCiudadano;
    }

    public int getIdCargo() {
        return idcargo;
    }

    public void setIdCargo(int idCargo) {
        this.idcargo = idCargo;
    }

    public String getIntencionVoto() {
        return intencionvoto;
    }

    public void setIntencionVoto(String intencionVoto) {
        this.intencionvoto = intencionVoto;
    }

    public int getIdCandidato() {
        return idcandidato;
    }

    public void setIdCandidato(int idCandidato) {
        this.idcandidato = idCandidato;
    }

    public String getNombreCargo() {
        return nombrecargo;
    }

    public String getNombreCandidato() {
        return nombrecandidato;
    }

    public void setNombreCargo(String nombrecargo) {
        this.nombrecargo = nombrecargo;
    }

    public void setNombreCandidato(String nombrecandidato) {
        this.nombrecandidato = nombrecandidato;
    }

    public String getPromovido() {
        return promovido;
    }

    public void setPromovido(String promovido) {
        this.promovido = promovido;
    }

    public static List<CiudadanoIntencion> resulsetToIntencionCiudadano(ResultSet resultSet) {
        ResulSetMapping<CiudadanoIntencion> mapping = new ResulSetMapping<>();
        CiudadanoIntencion ciudadanoIntencion = new CiudadanoIntencion();
        try {
            if(!resultSet.isBeforeFirst()) {
                return new ArrayList<>();
            }
        } catch (SQLException e) {
            Log.d(TAG, "resulsetToIntencionCiudadano: ",e);
            return null;
        }
        List<CiudadanoIntencion> ciudadanoIntencionList = mapping.resulsetConvert(ciudadanoIntencion,resultSet);
        if(ciudadanoIntencionList == null || ciudadanoIntencionList.isEmpty()) {
            return null;
        }
        return ciudadanoIntencionList;
    }
}
