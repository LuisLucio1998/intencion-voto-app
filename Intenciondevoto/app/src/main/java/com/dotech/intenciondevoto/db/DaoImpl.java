package com.dotech.intenciondevoto.db;

import android.util.Log;

import com.dotech.intenciondevoto.db.tables.Ciudadano;
import com.j256.ormlite.dao.Dao;

import java.sql.SQLException;
import java.util.List;

public class DaoImpl<T> {
    public static final String TAG = DaoImpl.class.getName();

    private final Class<T> tClass;
    private final DbHelper<T> helper;

    public DaoImpl(Class<T> tClass, DbHelper<T> helper) {
        this.tClass = tClass;
        this.helper = helper;
    }

    public Dao<T, Object> getDao() throws SQLException {
        return helper.getDao(tClass);
    }

    public boolean insertOrUpdate(T object) throws SQLException {
        Dao.CreateOrUpdateStatus status = helper.createOrUpdate(object);
        return status.isUpdated() || status.isCreated();
    }

    public Class<T> gettClass() {
        return tClass;
    }

    public List<T> getAll() {
        return helper.selectAll();
    }

    public boolean deleteAll() {
        boolean isDelete = false;
        try {
            getDao().deleteBuilder().delete();
            isDelete = true;
        } catch (SQLException throwables) {
            Log.d(TAG, "deleteAll: " + throwables);
        }
        return isDelete;
    }

    public boolean insertAll(List<T> objects) {
        try {
            for (T object : objects) {
                Dao.CreateOrUpdateStatus status = helper.createOrUpdate(object);
                if (!(status.isUpdated() || status.isCreated())) {
                    Log.d(TAG, "insertAll: no se inserto el siguiente objeto" + objects);
                }
            }
            return true;
        } catch (SQLException e) {
            Log.d(TAG, "insertAll: err ", e);
            return false;
        }
    }
}
