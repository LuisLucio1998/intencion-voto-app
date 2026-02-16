package com.dotech.intenciondevoto.db.tables;

import android.util.Log;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.io.Serializable;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
@DatabaseTable(tableName = "ctCiudadano")

public class Ciudadano implements Serializable {
    public static final String TAG = Ciudadano.class.getName();
    @DatabaseField(id = true)
    private int id;
    @DatabaseField()
    private String nombre;

    @DatabaseField()
    private String apellido;
    @DatabaseField()
    private String sexo;
    @DatabaseField()
    private String edad;
    @DatabaseField()
    private String telefono;
    @DatabaseField()
    private String correoelectronico;
    @DatabaseField()
    private String ine;
    @DatabaseField()
    private String intenciondevoto;
    @DatabaseField()
    private double latitude;
    @DatabaseField()
    private double longitude;

    @DatabaseField()
    private String notas;
    @DatabaseField()
    private int externalId;
    @DatabaseField()
    private int viviendaId;
    @DatabaseField()
    private Date fecha;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public String getEdad() {
        return edad;
    }

    public void setEdad(String edad) {
        this.edad = edad;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreoelectronico() {
        return correoelectronico;
    }

    public void setCorreoelectronico(String correoelectronico) {
        this.correoelectronico = correoelectronico;
    }

    public String getIne() {
        return ine;
    }

    public void setIne(String ine) {
        this.ine = ine;
    }

    public String getIntenciondevoto() {
        return intenciondevoto;
    }

    public void setIntenciondevoto(String intenciondevoto) {
        this.intenciondevoto = intenciondevoto;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getNotas() {
        return notas;
    }

    public void setNotas(String notas) {
        this.notas = notas;
    }

    public int getExternalId() {
        return externalId;
    }

    public void setExternalId(int externalId) {
        this.externalId = externalId;
    }

    public int getViviendaId() {
        return viviendaId;
    }

    public void setViviendaId(int viviendaId) {
        this.viviendaId = viviendaId;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public static List<Ciudadano> resulsetToCiudadano(ResultSet resultSet) {
        ResulSetMapping<Ciudadano> mapping = new ResulSetMapping<>();
        Ciudadano ciudadano = new Ciudadano();
        try {
            if(!resultSet.isBeforeFirst()) {
                return new ArrayList<>();
            }
        } catch (SQLException e) {
            Log.d(TAG, "resulsetToCiudadano: ",e);
            return null;
        }
        List<Ciudadano> ciudadanoList = mapping.resulsetConvert(ciudadano,resultSet);
        if(ciudadanoList == null || ciudadanoList.isEmpty()) {
            return null;
        }
        return ciudadanoList;
    }
}
