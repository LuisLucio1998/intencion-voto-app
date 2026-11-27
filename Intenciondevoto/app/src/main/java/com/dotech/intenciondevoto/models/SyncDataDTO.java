package com.dotech.intenciondevoto.models;

import com.dotech.intenciondevoto.db.tables.Ciudadano;
import com.dotech.intenciondevoto.db.tables.CiudadanoIntencion;
import com.dotech.intenciondevoto.db.tables.Vivienda;

import java.util.List;

public class SyncDataDTO {
    private List<Vivienda> viviendas;
    private List<Ciudadano> ciudadanos;
    private List<CiudadanoIntencion> intenciones;

    // Getters y Setters
    public List<Vivienda> getViviendas() {
        return viviendas;
    }

    public void setViviendas(List<Vivienda> viviendas) {
        this.viviendas = viviendas;
    }

    public List<Ciudadano> getCiudadanos() {
        return ciudadanos;
    }

    public void setCiudadanos(List<Ciudadano> ciudadanos) {
        this.ciudadanos = ciudadanos;
    }

    public List<CiudadanoIntencion> getIntenciones() {
        return intenciones;
    }

    public void setIntenciones(List<CiudadanoIntencion> intenciones) {
        this.intenciones = intenciones;
    }
}