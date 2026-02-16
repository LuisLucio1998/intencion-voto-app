package com.dotech.intenciondevoto.recyclerviews.listado_ciudadano;

import java.io.Serializable;
import java.util.HashMap;

public class CiudadanoItem {
    private String edad;
    private String nombre;
    private String apellido;
    private String sexo;
    private String telefono;
    private String ine;
    private String correoelectronico;
    private IntencionItem[] intencionesVotos; // key es el cargo, y value si intencion
    private int idCiudadano;
    private int idVivienda;
    public String getEdad() {
        return edad;
    }

    public void setEdad(String edad) {
        this.edad = edad;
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

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getIne() {
        return ine;
    }

    public void setIne(String ine) {
        this.ine = ine;
    }

    public String getCorreoelectronico() {
        return correoelectronico;
    }

    public void setCorreoelectronico(String correoelectronico) {
        this.correoelectronico = correoelectronico;
    }

    public IntencionItem[] getIntencionesVotos() {
        return intencionesVotos;
    }

    public void setIntencionesVotos(IntencionItem[] intencionesVotos) {
        this.intencionesVotos = intencionesVotos;
    }

    public int getIdCiudadano() {
        return idCiudadano;
    }

    public void setIdCiudadano(int idCiudadano) {
        this.idCiudadano = idCiudadano;
    }

    public int getIdVivienda() {
        return idVivienda;
    }

    public void setIdVivienda(int idVivienda) {
        this.idVivienda = idVivienda;
    }

    public static class IntencionItem {
        private final String cargo;
        private final String intencionVoto;
        private final boolean promovido;
        public IntencionItem(String cargo, String intencionVoto, String promovido) {
            this.cargo = cargo;
            this.intencionVoto = intencionVoto;
            this.promovido = promovido.equals("Si");
        }

        public String getCargo() {
            return cargo;
        }

        public String getIntencionVoto() {
            return intencionVoto;
        }

        public boolean isPromovido() {
            return promovido;
        }
    }
}
