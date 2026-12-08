package com.dotech.intenciondevoto.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.dotech.intenciondevoto.db.tables.Candidato;
import com.dotech.intenciondevoto.db.tables.Cargo;
import com.dotech.intenciondevoto.db.tables.Ciudadano;
import com.dotech.intenciondevoto.db.tables.CiudadanoIntencion;
import com.dotech.intenciondevoto.db.tables.Distrito;
import com.dotech.intenciondevoto.db.tables.Estado;
import com.dotech.intenciondevoto.db.tables.Municipio;
import com.dotech.intenciondevoto.db.tables.Parametros;
import com.dotech.intenciondevoto.db.tables.Partido;
import com.dotech.intenciondevoto.db.tables.SegmentoCategorias;
import com.dotech.intenciondevoto.db.tables.Usuario;
import com.dotech.intenciondevoto.db.tables.UsuarioCandidatos;
import com.dotech.intenciondevoto.db.tables.Vivienda;
import com.dotech.intenciondevoto.utils.Common;
import com.j256.ormlite.android.apptools.OrmLiteSqliteOpenHelper;
import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.support.ConnectionSource;
import com.j256.ormlite.table.TableUtils;

import java.sql.SQLException;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class DbHelper extends OrmLiteSqliteOpenHelper {
    public static final String TAG = DbHelper.class.getSimpleName();

    // Configuración de la base de datos
    private static final String DATABASE_NAME = "intencion_voto_v1.sqlite";
    private static final int DATABASE_VERSION = 4;

    // Singleton para evitar fugas de memoria (Memory Leaks)
    private static DbHelper instance;

    // Caché de DAOs para mejorar el rendimiento
    private final Map<Class<?>, Dao<?, ?>> daoCache = new ConcurrentHashMap<>();

    public static synchronized DbHelper getHelper(Context context) {
        if (instance == null) {
            // Usamos applicationContext para que el helper sobreviva a cambios de Activities
            instance = new DbHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DbHelper(Context context) {
        // OrmLite maneja automáticamente la creación y apertura del archivo
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase database, ConnectionSource connectionSource) {
        try {
            Log.i(TAG, "Creando base de datos y tablas...");

            // Tablas de Catálogos y Usuarios
            createTableIfNotExists(Candidato.class);
            createTableIfNotExists(Cargo.class);
            createTableIfNotExists(Ciudadano.class);
            createTableIfNotExists(CiudadanoIntencion.class);
            createTableIfNotExists(Distrito.class);
            createTableIfNotExists(Estado.class);
            createTableIfNotExists(Municipio.class);
            createTableIfNotExists(Parametros.class);
            createTableIfNotExists(Partido.class);
            createTableIfNotExists(SegmentoCategorias.class);
            createTableIfNotExists(Usuario.class);
            createTableIfNotExists(UsuarioCandidatos.class);
            createTableIfNotExists(Vivienda.class);

            Log.i(TAG, "Todas las tablas han sido creadas con éxito.");
        } catch (Exception e) {
            Common.logError(TAG, "Error crítico al crear las tablas de la base de datos", e);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase database, ConnectionSource connectionSource, int oldVersion, int newVersion) {
        // Lógica de migración (por ahora borramos y recreamos)
        try {
            Log.i(TAG, "Actualizando base de datos de v" + oldVersion + " a v" + newVersion);
            // TableUtils.dropTable(connectionSource, TuClase.class, true);
            onCreate(database, connectionSource);
        } catch (Exception e) {
            Common.logError(TAG, "Error al actualizar la base de datos", e);
        }
    }

    /**
     * Asegura que una tabla existe. Útil para tu arquitectura de servicios genéricos.
     */
    public <T> void createTableIfNotExists(Class<T> clazz) {
        try {
            TableUtils.createTableIfNotExists(getConnectionSource(), clazz);
        } catch (SQLException e) {
            Common.logError(TAG, "No se pudo crear la tabla: " + clazz.getSimpleName(), e);
        }
    }

    /**
     * Obtiene un DAO de forma segura y eficiente usando caché.
     */
    @Override
    @SuppressWarnings("unchecked")
    public <D extends Dao<T, ?>, T> D getDao(Class<T> clazz) throws SQLException {
        if (!daoCache.containsKey(clazz)) {
            D dao = super.getDao(clazz);
            daoCache.put(clazz, dao);
        }
        return (D) daoCache.get(clazz);
    }

    @Override
    public void close() {
        super.close();
        daoCache.clear();
        instance = null;
    }
}
