package com.dotech.intenciondevoto.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.j256.ormlite.android.apptools.OrmLiteSqliteOpenHelper;
import com.j256.ormlite.dao.Dao;
import com.j256.ormlite.support.ConnectionSource;
import com.j256.ormlite.table.DatabaseTableConfig;
import com.j256.ormlite.table.TableUtils;

import java.io.File;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DbHelper<T> extends OrmLiteSqliteOpenHelper {
    public static final String TAG = DbHelper.class.getName();
    private final Class<T> tableClass;
    private Dao myDao;

    /**
     * Crea el db helper de la bd.
     * Verifica si la base de datos existe, ademas de verificar si la tabla de la clase
     * existe en la base de datos
     * @param context         Associated content from the application. This is needed to locate the database.
     * @param databaseVersion Version of the database we are opening. This causes {@link #onUpgrade(SQLiteDatabase, int, int)} to be
     */
    public DbHelper(Context context, int databaseVersion, String dbPath, Class<T> tableClass) {
        super(context, dbPath, null, databaseVersion);
        File dbFile = context.getDatabasePath(dbPath);
        SQLiteDatabase database = SQLiteDatabase.openOrCreateDatabase(dbFile, null);
        this.tableClass = tableClass;
        try {
            this.myDao = getDao(tableClass);
            if (!tableExist(database, DatabaseTableConfig.extractTableName(connectionSource.getDatabaseType(), tableClass))) {
                onCreate(database, myDao.getConnectionSource());
            }
        } catch (SQLException throwables) {
            Log.e(TAG, "DbOcrHelper: ", throwables);
        }
    }

    /**
     * What to do when your database needs to be created. Usually this entails creating the tables and loading any
     * initial data.
     *
     * <p>
     * <b>NOTE:</b> You should use the connectionSource argument that is passed into this method call or the one
     * returned by getConnectionSource(). If you use your own, a recursive call or other unexpected results may result.
     * </p>
     *
     * @param database         Database being created.
     * @param connectionSource conn
     */
    @Override
    public void onCreate(SQLiteDatabase database, ConnectionSource connectionSource) {
        try {
            TableUtils.createTableIfNotExists(connectionSource, tableClass);
        } catch (SQLException throwables) {
            Log.e(TAG, "onCreate: ", throwables);
        }
    }

    /**
     * What to do when your database needs to be updated. This could mean careful migration of old data to new data.
     * Maybe adding or deleting database columns, etc..
     *
     * <p>
     * <b>NOTE:</b> You should use the connectionSource argument that is passed into this method call or the one
     * returned by getConnectionSource(). If you use your own, a recursive call or other unexpected results may result.
     * </p>
     *
     * @param database         Database being upgraded.
     * @param connectionSource To use get connections to the database to be updated.
     * @param oldVersion       The version of the current database so we can know what to do to the database.
     * @param newVersion version
     */
    @Override
    public void onUpgrade(SQLiteDatabase database, ConnectionSource connectionSource, int oldVersion, int newVersion) {
        try {
            if (tableExist(database, DatabaseTableConfig.extractTableName(connectionSource.getDatabaseType(), tableClass))) {
                TableUtils.dropTable(connectionSource, tableClass, false);
            }
            onCreate(database, connectionSource);
        } catch (SQLException throwables) {
            Log.e(TAG, "onUpgrade: ", throwables);
        }
    }

    private boolean tableExist(SQLiteDatabase database, String tableName) {
        boolean tableExist = false;
        try {
            database.query(tableName, null, null, null, null, null, null);
            tableExist = true;
        } catch (Exception e) {
            Log.e(TAG, "checkTableExist: ", e);
        }
        return tableExist;
    }

    @Override
    public <D extends Dao<k, ?>, k> D getDao(Class<k> clazz) throws SQLException {
        return super.getDao(clazz);
    }

    public <K> List<K> selectAll() {
        try {
            return myDao.queryForAll();
        } catch (SQLException throwables) {
            Log.d(TAG, "deleteAll: "+ throwables);
        }
        return new ArrayList<>();
    }

    public <K> Dao.CreateOrUpdateStatus createOrUpdate(T obj) throws SQLException {
        return myDao.createOrUpdate(obj);
    }

    @Override
    public void close() {
        super.close();
    }
}
