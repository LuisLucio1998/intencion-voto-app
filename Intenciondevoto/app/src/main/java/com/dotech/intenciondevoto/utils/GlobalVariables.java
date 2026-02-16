package com.dotech.intenciondevoto.utils;

import com.dotech.intenciondevoto.db.tables.Usuario;


public class GlobalVariables {
    private static Usuario usuario = null;
    private GlobalVariables() {}

    public static void setUsuario(Usuario usuario) {
        GlobalVariables.usuario = usuario;
    }

    public static Usuario getUsuario() {
        return usuario;
    }
}
