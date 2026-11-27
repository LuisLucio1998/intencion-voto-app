package com.dotech.intenciondevoto.db.serviceimpl;

import android.content.Context;
import android.util.Log;

import com.dotech.intenciondevoto.db.DaoImpl;
import com.dotech.intenciondevoto.db.DbHelper;
import com.dotech.intenciondevoto.utils.Common;
import com.j256.ormlite.stmt.QueryBuilder;
import com.j256.ormlite.stmt.Where;

import java.sql.SQLException;
import java.util.List;

public class DBServiceImpl<T> {
    protected final DbHelper dbHelper;
    protected final DaoImpl<T> daoImpl;
    protected String lasterrorDB;
    protected String TAG;
    private final String idTable;

    public DBServiceImpl(Context context, Class<T> clazz) {
        this(context, clazz, "id");
    }

    public DBServiceImpl(Context context, Class<T> clazz, String idTable) {
        this.dbHelper = DbHelper.getHelper(context);
        this.TAG = clazz.getName();
        this.idTable = idTable;
        daoImpl = new DaoImpl<>(clazz, dbHelper);
    }

    public String getLastErrorDB() {
        return lasterrorDB;
    }

    public void saveLastErrorDB(String lasterror) {
        this.lasterrorDB = lasterror;
    }

    public List<T> getAll() {
        return daoImpl.getAll();
    }

    public int add(T t) {
        try {
            daoImpl.insertOrUpdate(t);
            return -1;
        } catch (Exception e) {
            Common.logError(TAG, "add: "+ e.getMessage());
            lasterrorDB = "No se pudo insertar: " + e.getMessage();
            return -2;
        }
    }

    public boolean deleteById(int id) {
        try {
            int count = daoImpl.getDao().deleteById(id);
            return count > 0;
        } catch (SQLException e) {
            Common.logError(TAG, "deleteById: " + e);
            lasterrorDB = "No se pudo borrar: " + e.getMessage();
            return false;
        }
    }

    public T getById(int id) {
        try {
            QueryBuilder<T, ?> qb = daoImpl.getDao().queryBuilder();
            Where<T, ?> where = qb.where();
            where.eq(idTable, id);
            return qb.queryForFirst();
        } catch (SQLException e) {
            Common.logError(TAG, "getById: "+ e.getMessage());
            lasterrorDB = "No se pudo obtener este valor: " + e.getMessage();
            return null;
        }
    }

    /**
     * Agrega una lista de objetos a la base de datos.
     * @param list lista
     * @param deletePrevious eliminar los datos anteriores
     * @return retorna la posicion en la que fallo un registro
     *          -1 si no hubo errores
     *          -2 si hubo un error al eliminar los datos anteriores
     */
    public int addAll(List<T> list, boolean deletePrevious) {
        try {
            if (deletePrevious) {
                deleteAll();
            }
            for (int i = 0; i < list.size(); i++) {
                if (!daoImpl.insertOrUpdate(list.get(i))) {
                    Common.logError(TAG, "addAll: no se inserto este valor" + list.get(i));
                    return i;
                }
            }
        } catch (Exception e) {
            Common.logError(TAG, "addAll exception: " + e.getMessage());
            lasterrorDB = "No se pudo insertar: " + e.getMessage();
            return -2;
        }
        return -1;
    }

    public int addAll(List<T> list) {
        return addAll(list, true);
    }

    public void deleteAll() {
        daoImpl.deleteAll();
    }

}
