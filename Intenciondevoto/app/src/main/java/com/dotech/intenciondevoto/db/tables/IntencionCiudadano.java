package com.dotech.intenciondevoto.db.tables;

import android.util.Log;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@DatabaseTable(tableName = "tbCiudadanoIntencion")

public class IntencionCiudadano {
    public static final String TAG = IntencionCiudadano.class.getName();
    @DatabaseField(id = true)
    private int id;
    @DatabaseField()
    private int idCiudadano;

    @DatabaseField()
    private int idCargo;
    @DatabaseField()
    private String intencionVoto;
    @DatabaseField()
    private int idCandidato;

    // no existen en la tabla de base de datos pero se agregaron para no tener que hacer join a cada rato por el nombre y cargo
    @DatabaseField()
    private String nombreCargo;

    @DatabaseField()
    private String nombreCandidato;
    @DatabaseField()
    private String promovido;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdCiudadano() {
        return idCiudadano;
    }

    public void setIdCiudadano(int idCiudadano) {
        this.idCiudadano = idCiudadano;
    }

    public int getIdCargo() {
        return idCargo;
    }

    public void setIdCargo(int idCargo) {
        this.idCargo = idCargo;
    }

    public String getIntencionVoto() {
        return intencionVoto;
    }

    public void setIntencionVoto(String intencionVoto) {
        this.intencionVoto = intencionVoto;
    }

    public int getIdCandidato() {
        return idCandidato;
    }

    public void setIdCandidato(int idCandidato) {
        this.idCandidato = idCandidato;
    }

    public String getNombreCargo() {
        return nombreCargo;
    }

    public String getNombreCandidato() {
        return nombreCandidato;
    }

    public void setNombreCargo(String nombreCargo) {
        this.nombreCargo = nombreCargo;
    }

    public void setNombreCandidato(String nombreCandidato) {
        this.nombreCandidato = nombreCandidato;
    }

    public String getPromovido() {
        return promovido;
    }

    public void setPromovido(String promovido) {
        this.promovido = promovido;
    }

    public static List<IntencionCiudadano> resulsetToIntencionCiudadano(ResultSet resultSet) {
        ResulSetMapping<IntencionCiudadano> mapping = new ResulSetMapping<>();
        IntencionCiudadano intencionCiudadano = new IntencionCiudadano();
        try {
            if(!resultSet.isBeforeFirst()) {
                return new ArrayList<>();
            }
        } catch (SQLException e) {
            Log.d(TAG, "resulsetToIntencionCiudadano: ",e);
            return null;
        }
        List<IntencionCiudadano> intencionCiudadanoList = mapping.resulsetConvert(intencionCiudadano,resultSet);
        if(intencionCiudadanoList == null || intencionCiudadanoList.isEmpty()) {
            return null;
        }
        return intencionCiudadanoList;
    }
}
