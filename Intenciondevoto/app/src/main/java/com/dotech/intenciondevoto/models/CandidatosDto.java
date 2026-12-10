package com.dotech.intenciondevoto.models;

import java.util.Objects;

public class CandidatosDto {
    private final int idCargo;
    private final String nombre;
    private final String promovido;

    private final int idCandidato;
    public CandidatosDto(int idCargo, String nombre, String promovido, int idCandidato) {
        if(!Objects.equals(promovido, "Si")) {
            promovido = "No";
        }
        this.idCargo = idCargo;
        this.promovido = promovido;
        this.nombre = nombre;
        this.idCandidato = idCandidato;
    }

    public int getIdCargo() {
        return idCargo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getPromovido() {
        return promovido;
    }

    public int getIdCandidato() {
        return idCandidato;
    }
}