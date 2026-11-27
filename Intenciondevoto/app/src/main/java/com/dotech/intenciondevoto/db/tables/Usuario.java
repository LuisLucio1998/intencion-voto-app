package com.dotech.intenciondevoto.db.tables;

import androidx.annotation.NonNull;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.io.Serializable;

/**
 * Clase donde se crean las tablas de la base de datos interna del celular
 * con ormlite.
 */
@DatabaseTable(tableName = "ctUsuario")
public class Usuario implements Serializable {
    public static final String TAG = Usuario.class.getName();
    @DatabaseField(id = true)
    private int id;
    @DatabaseField()
    private String correo;

    @DatabaseField()
    private String nombre;
    @DatabaseField()
    private String apellido;
    @DatabaseField()
    private String telefono;
    @DatabaseField()
    private String coordinadornombre;
    @DatabaseField()
    private String coordinadorapellido;
    @DatabaseField()
    private int distrito;
    @DatabaseField(columnName = "estadoid")
    private int estadoId;
    @DatabaseField(columnName = "municipioid")
    private int municipioId;

    @DatabaseField(canBeNull = false, columnName = "isadmin")
    private boolean isAdmin;

    public int getId() {
        return id;
    }

    public String getCorreo() {
        return correo;
    }


    public String getNombre() {
        return nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getCoordinadornombre() {
        return coordinadornombre;
    }

    public String getCoordinadorapellido() {
        return coordinadorapellido;
    }

    public int getDistrito() {
        return distrito;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }


    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public void setCoordinadornombre(String coordinadornombre) {
        this.coordinadornombre = coordinadornombre;
    }

    public void setCoordinadorapellido(String coordinadorapellido) {
        this.coordinadorapellido = coordinadorapellido;
    }

    public void setDistrito(int distrito) {
        this.distrito = distrito;
    }

    public int getEstadoId() {
        return estadoId;
    }

    public void setEstadoId(int estadoId) {
        this.estadoId = estadoId;
    }

    public int getMunicipioId() {
        return municipioId;
    }

    public void setMunicipioId(int municipioId) {
        this.municipioId = municipioId;
    }

    public boolean getIsadmin() {
        return isAdmin;
    }

    public void setIsadmin(boolean isadmin) {
        this.isAdmin = isadmin;
    }

    @NonNull
    @Override
    public String toString() {
        return  "user " + nombre + ", correo " + correo + ", id " + id;
    }
}
