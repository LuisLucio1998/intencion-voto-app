package com.dotech.intenciondevoto.db.tables;

import android.util.Log;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@DatabaseTable(tableName = "ctUsuarioCandidatos")
public class UsuarioCandidatos {
    public static final String TAG = UsuarioCandidatos.class.getName();
    @DatabaseField(id = true)
    private int id;
    @DatabaseField()
    private int idusuario;

    @DatabaseField()
    private int candidatoid;

    // no existen en la tabla de base de datos pero se agregaron para no tener que hacer join a cada rato por el nombre y cargo
    @DatabaseField()
    private String nombrecargo;

    @DatabaseField()
    private String nombrecandidato;

    @DatabaseField()
    private int idcargo;

    public int getId() {
        return id;
    }

    public int getIdUsuario() {
        return idusuario;
    }

    public int getCandidatoid() {
        return candidatoid;
    }

    public int getIdcargo() {
        return idcargo;
    }

    public String getNombreCandidato() {
        return nombrecandidato;
    }

    public String getNombreCargo() {
        return nombrecargo;
    }

    public static List<UsuarioCandidatos> resulsetToUsuarioCandidatos(ResultSet resultSet) {
        ResulSetMapping<UsuarioCandidatos> mapping = new ResulSetMapping<>();
        UsuarioCandidatos usuarioCandidatos = new UsuarioCandidatos();
        try {
            if(!resultSet.isBeforeFirst()) {
                return new ArrayList<>();
            }
        } catch (SQLException e) {
            Log.d(TAG, "resulsetToUsuarioCandidatos: ",e);
            return null;
        }
        List<UsuarioCandidatos> usuarioCandidatosList = mapping.resulsetConvert(usuarioCandidatos,resultSet);
        if(usuarioCandidatosList == null || usuarioCandidatosList.isEmpty()) {
            return null;
        }
        return usuarioCandidatosList;
    }
}
