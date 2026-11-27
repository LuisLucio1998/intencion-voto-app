package com.dotech.intenciondevoto.db;

import android.util.Log;

import com.dotech.intenciondevoto.utils.Common;
import com.j256.ormlite.dao.Dao;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DaoImpl<T> {
    public static final String TAG = DaoImpl.class.getSimpleName();

    private final Class<T> tClass;
    private final DbHelper helper;

    public DaoImpl(Class<T> tClass, DbHelper helper) {
        this.tClass = tClass;
        this.helper = helper;
    }

    /**
     * Obtiene el DAO directamente desde el Helper Singleton
     */
    public Dao<T, Object> getDao() throws SQLException {
        return helper.getDao(tClass);
    }

    /**
     * Corregido: Usa el métdodo createOrUpdate del DAO propio de ORMLite
     */
    public boolean insertOrUpdate(T object) {
        try {
            Dao.CreateOrUpdateStatus status = getDao().createOrUpdate(object);
            return status.isUpdated() || status.isCreated();
        } catch (SQLException e) {
            Common.logError(TAG, "Error en insertOrUpdate para " + tClass.getSimpleName(), e);
            return false;
        }
    }

    /**
     * Corregido: Usa queryForAll directamente del DAO
     */
    public List<T> getAll() {
        try {
            return getDao().queryForAll();
        } catch (SQLException e) {
            Common.logError(TAG, "Error en getAll para " + tClass.getSimpleName(), e);
            return new ArrayList<>(); // Retornar lista vacía en lugar de null para evitar crashes
        }
    }

    public boolean deleteAll() {
        try {
            getDao().deleteBuilder().delete();
            return true;
        } catch (SQLException e) {
            Common.logError(TAG, "Error en deleteAll para " + tClass.getSimpleName(), e);
            return false;
        }
    }

    /**
     * OPTIMIZADO: Usa transacciones por lotes (Batch)
     * Esto arregla el error "transactions in progress" y es mucho más rápido.
     */
    public boolean insertAll(final List<T> objects) {
        if (objects == null || objects.isEmpty()) return true;
        try {
            // Ejecuta todas las inserciones en una Sola Transacción
            getDao().callBatchTasks(() -> {
                for (T object : objects) {
                    getDao().createOrUpdate(object);
                }
                return null;
            });
            return true;
        } catch (Exception e) {
            Common.logError(TAG, "Error en insertAll (Batch) para " + tClass.getSimpleName(), e);
            return false;
        }
    }
}