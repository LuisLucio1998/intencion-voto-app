package com.dotech.intenciondevoto.db.tables;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.io.Serializable;
import java.util.Date;

@DatabaseTable(tableName = "tbCiudadano")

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
    private int edad;
    @DatabaseField()
    private String telefono;
    @DatabaseField()
    private String correoelectronico;
    @DatabaseField()
    private String ine;
    @DatabaseField()
    private double latitude;
    @DatabaseField()
    private double longitude;

    @DatabaseField()
    private String notas;
    @DatabaseField()
    private int externalid;
    @DatabaseField()
    private int viviendaid;
    @DatabaseField()
    private Date fecha;
    @DatabaseField()
    private int idsegmento;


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

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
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
        return externalid;
    }

    public void setExternalId(int externalId) {
        this.externalid = externalId;
    }

    public int getViviendaId() {
        return viviendaid;
    }

    public void setViviendaId(int viviendaId) {
        this.viviendaid = viviendaId;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public int getIdsegmento() {
        return idsegmento;
    }

    public void setIdsegmento(int idsegmento) {
        this.idsegmento = idsegmento;
    }
}
