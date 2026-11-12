package com.dotech.intenciondevoto.db.serviceimpl;

import android.content.Context;
import android.util.Log;

import com.dotech.intenciondevoto.db.DaoImpl;
import com.dotech.intenciondevoto.db.DbHelper;
import com.j256.ormlite.stmt.QueryBuilder;
import com.j256.ormlite.stmt.Where;

import java.sql.SQLException;
import java.util.List;

class DBServiceImpl<T> {
    public static final String DATABASE_NAME = "intencion_voto_new.sqlite";
    public static final int DB_VERSION = 8;
    protected final DbHelper<T> dbHelper;
    protected final DaoImpl<T> daoImpl;
    protected String lasterror;
    protected String TAG;
    private final String idTable;

    public DBServiceImpl(Context context, Class<T> clazz) {
        this(context, clazz, "id");
    }
    public DBServiceImpl(Context context, Class<T> clazz, String idTable) {
        this.dbHelper = new DbHelper<T>(context, DB_VERSION, DATABASE_NAME, clazz);
        this.TAG = clazz.getName();
        this.idTable = idTable;
        daoImpl = new DaoImpl<>(clazz, dbHelper);
    }

    public String getLastError() {
        return lasterror;
    }

    public List<T> getAll() {
        return daoImpl.getAll();
    }

    public boolean add(T t) {
        try {
            return daoImpl.insertOrUpdate(t);
        } catch (SQLException throwables) {
            this.lasterror = throwables.getMessage();
            Log.d(TAG, "addUser: " + throwables);
            return false;
        }
    }

    public boolean deleteById(int id) {
        try {
            int count = daoImpl.getDao().deleteById(id);
            return count > 0;
        } catch (SQLException e) {
            Log.d(TAG, "deleteById: ", e);
            lasterror = "No se pudo borrar: " + e.getMessage();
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
            Log.d(TAG, "getById: ", e);
            lasterror = "No se pudo obtener este valor: " + e.getMessage();
            return null;
        }
    }

    public boolean addAll(List<T> list, boolean deletePrevious) {
        try {
            if(deletePrevious) {
                deleteAll();
            }
            for (T t : list) {
                if (!daoImpl.insertOrUpdate(t)) {
                    Log.d(TAG, "addAll: no se inserto este valor" + t);
                }
            }
            return true;
        } catch (SQLException e) {
            Log.d(TAG, "addAll: err ", e);
            lasterror = "No se pudo insertar los valores, error : " + e.getMessage();
            return false;
        }
    }
    public boolean addAll(List<T> list) {
        return addAll(list, true);
    }

    public void deleteAll() {
        daoImpl.deleteAll();
    }

}
