package com.dotech.intenciondevoto.network;

import android.os.StrictMode;

import com.dotech.intenciondevoto.utils.Common;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

/**
 * Clase donde se realiza la conexion de base de datos del dispositivo a postgresql
 */
public class DBPostgresqlConnection {

    Connection conexion = null;
    private static final String url = "tramway.proxy.rlwy.net";
    private static final String port = "31438";
    private static final String database = "railway";

    //Creamos nuestra funcion para Conectarnos a Postgresql
    public Connection conexionBD() {
        try {
            StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
            StrictMode.setThreadPolicy(policy);
            Class.forName("org.postgresql.Driver");
            Properties props = new Properties();
            props.setProperty("user", "postgres");
            props.setProperty("password", "YjzNRdfNigkfmmGwSuVgGLIPnzZioOuf");
            props.setProperty("tcpKeepAlive", "true");
            conexion = DriverManager.getConnection("jdbc:postgresql://" + url + ":" + port + "/" + database, props);
            conexion.setAutoCommit(true);
        } catch (Exception er) {
            System.err.println("Error Conexion" + er);
            return null;
        }
        return conexion;
    }

    //Creamos la funcion para Cerrar la Conexion
    protected void closeConnection(Connection con) throws Exception {
        con.close();
    }
}
