package com.dotech.intenciondevoto.db.tables;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

@DatabaseTable(tableName = "ctUsuarioCandidatos")
public class UsuarioCandidatos {
    public static final String TAG = UsuarioCandidatos.class.getName();
    @DatabaseField(id = true)
    private int id;
    @DatabaseField(columnName = "idusuario")
    private int idUsuario;

    @DatabaseField(columnName = "idcandidato")
    private int idCandidato;

    // no existen en la tabla de base de datos pero se agregaron para no tener que hacer join a cada rato por el nombre y cargo
    @DatabaseField()
    private String nombrecargo;

    @DatabaseField()
    private String nombrecandidato;

    @DatabaseField(columnName = "idcargo")
    private int idCargo;

    public int getId() {
        return id;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public int getIdCandidato() {
        return idCandidato;
    }

    public int getIdcargo() {
        return idCargo;
    }

    public String getNombreCandidato() {
        return nombrecandidato;
    }

    public String getNombreCargo() {
        return nombrecargo;
    }
}
