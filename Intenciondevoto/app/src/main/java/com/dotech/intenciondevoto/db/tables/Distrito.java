package com.dotech.intenciondevoto.db.tables;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

@DatabaseTable(tableName = "ctDistrito")

public class Distrito {
    public static final String TAG = Distrito.class.getName();
    @DatabaseField(id = true)
    private int id;
    @DatabaseField(columnName = "idestado")
    private int idEstado;
    @DatabaseField()
    private int numero;

    public int getId() {
        return id;
    }

    public int getIdEstado() {
        return idEstado;
    }

    public int getNumero() {
        return numero;
    }
}
