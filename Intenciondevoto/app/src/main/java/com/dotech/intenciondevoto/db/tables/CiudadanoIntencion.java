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
    @DatabaseField(columnName = "idciudadano")
    private int idCiudadano;

    @DatabaseField(columnName = "idcargo")
    private int idCargo;
    @DatabaseField(columnName = "intencionvoto")
    private String intencionVoto;
    @DatabaseField(columnName = "idcandidato")
    private int idCandidato;
    @DatabaseField()
    private String promovido;

    // no existen en la tabla de base de datos pero se agregaron para no tener que hacer join a cada rato por el nombre y cargo
    @DatabaseField()
    private String nombrecargo;

    @DatabaseField()
    private String nombrecandidato;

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
}
