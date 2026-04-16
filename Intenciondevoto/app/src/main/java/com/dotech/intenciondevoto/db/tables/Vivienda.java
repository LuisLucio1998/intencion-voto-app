package com.dotech.intenciondevoto.db.tables;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
@DatabaseTable(tableName = "ctVivienda")

public class Vivienda {
    public static final String TAG = Vivienda.class.getName();
    @DatabaseField(id = true)
    private int id;
    @DatabaseField()
    private String colonia;

    @DatabaseField()
    private String calle;
    @DatabaseField()
    private String numero;
    @DatabaseField()
    private String codigopostal;
    @DatabaseField()
    private int externalid;
    @DatabaseField()
    private int usuarioid;
    @DatabaseField()
    private String estado;
    @DatabaseField()
    private String municipio;
    @DatabaseField()
    protected boolean sincronizado;
    @DatabaseField()
    protected int personas;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getColonia() {
        return colonia;
    }

    public void setColonia(String colonia) {
        this.colonia = colonia;
    }

    public String getCalle() {
        return calle;
    }

    public void setCalle(String calle) {
        this.calle = calle;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getCodigopostal() {
        return codigopostal;
    }

    public void setCodigopostal(String codigopostal) {
        this.codigopostal = codigopostal;
    }

    public int getExternalId() {
        return externalid;
    }

    public void setExternalId(int externalId) {
        this.externalid = externalId;
    }

    public int getUsuarioId() {
        return usuarioid;
    }

    public void setUsuarioId(int usuarioId) {
        this.usuarioid = usuarioId;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getMunicipio() {
        return municipio;
    }

    public void setMunicipio(String municipio) {
        this.municipio = municipio;
    }

    public boolean isSincronizado() {
        return sincronizado;
    }

    public void setSincronizado(boolean sincronizado) {
        this.sincronizado = sincronizado;
    }

    public int getPersonas() {
        return personas;
    }

    public void setPersonas(int personas) {
        this.personas = personas;
    }

    public static List<Vivienda> resulsetToVivienda(ResultSet resultSet) {
        ResulSetMapping<Vivienda> mapping = new ResulSetMapping<>();
        Vivienda vivienda = new Vivienda();
        List<Vivienda> viviendaList = mapping.resulsetConvert(vivienda,resultSet);
        if(viviendaList == null || viviendaList.isEmpty()) {
            return new ArrayList<>();
        }
        // las que vienen del resulset vienen por defecto sincronizadas
        for (Vivienda vivienda1 : viviendaList) {
            vivienda1.setSincronizado(true);
        }
        return viviendaList;
    }

}
