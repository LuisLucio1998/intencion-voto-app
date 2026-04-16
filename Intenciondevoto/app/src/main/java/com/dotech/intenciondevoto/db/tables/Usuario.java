package com.dotech.intenciondevoto.db.tables;

import androidx.annotation.NonNull;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.sql.ResultSet;
import java.util.List;

/**
 * Clase donde se crean las tablas de la base de datos interna del celular
 * con ormlite.
 * Solo encapsule las variables de forma privada si estas se usan en la base de datos del servidor postgresql
 * porque la funcion @{@link Usuario#resulsetToUsuario(ResultSet)} necesita las variables privadas para hacer
 * el proceso de convertir el resulset del objeto que se obtiene de base de datos a la clase que se ocupa en ormlite
 * Si ocupa agregar una columna que solo existira en la base de datos de sqlite, encapsule la variable con protected.
 */
@DatabaseTable(tableName = "ctUsuario")
public class Usuario implements Serializable {
    public static final String TAG = Usuario.class.getName();
    @DatabaseField(id = true)
    private int id;
    @DatabaseField()
    private String correo;

    @DatabaseField()
    private String contrasena;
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
    private int iddistrito;
    @DatabaseField()
    private int estadoid;
    @DatabaseField()
    private int municipioid;
    public int getId() {
        return id;
    }

    public String getCorreo() {
        return correo;
    }

    public String getContrasena() {
        return contrasena;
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

    public int getIdDistrito() {
        return iddistrito;
    }


    public static Usuario resulsetToUsuario(ResultSet resultSet) {
        ResulSetMapping<Usuario> mapping = new ResulSetMapping<>();
        Usuario usuario = new Usuario();
        List<Usuario> usuarioList = mapping.resulsetConvert(usuario,resultSet);
        if(usuarioList == null || usuarioList.isEmpty()) {
            return null;
        }
        return usuarioList.get(0);
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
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

    public void setIdDistrito(int idDistrito) {
        this.iddistrito = idDistrito;
    }

    public int getEstadoId() {
        return estadoid;
    }

    public void setEstadoId(int estadoId) {
        this.estadoid = estadoId;
    }

    public int getMunicipioId() {
        return municipioid;
    }

    public void setMunicipioId(int municipioId) {
        this.municipioid = municipioId;
    }

    @NonNull
    @Override
    public String toString() {
        return  "user " + nombre + ", correo " + correo + ", id " + id;
    }
}
