package com.dotech.intenciondevoto.db.serviceimpl;

import android.content.Context;
import android.util.Log;

import com.dotech.intenciondevoto.db.service.IParametrosService;
import com.dotech.intenciondevoto.db.tables.Candidato;
import com.dotech.intenciondevoto.db.tables.Parametros;
import com.dotech.intenciondevoto.utils.Common;
import com.j256.ormlite.stmt.QueryBuilder;
import com.j256.ormlite.stmt.Where;

import java.sql.SQLException;

public class ParametrosServiceImpl extends DBServiceImpl<Parametros> implements IParametrosService {
    public ParametrosServiceImpl(Context context) {
        super(context, Parametros.class, "idparametro");

    }

    @Override
    public Parametros getByKey(String key) {
        lasterror = null;
        try {
            QueryBuilder<Parametros, ?> qb = daoImpl.getDao().queryBuilder();
            Where<Parametros, ?> where = qb.where();
            where.eq("key", key);
            return qb.queryForFirst();
        } catch (SQLException e) {
            Log.d(TAG, "getByKey: ", e);
            lasterror = "No se pudo obtener este parametro: " + e.getMessage();
            return null;
        }
    }

    @Override
    public int getYear() {
        Parametros parametros = getByKey("ID_YEAR");
        if (parametros == null) {
            return -1;
        }
        int year;
        try {
            year = Integer.parseInt(parametros.getValor());
        } catch (NumberFormatException ex) {
            lasterror = "No se pudo obtener el año actual de la eleccion, revise con el administrador este dato";
            return -1;
        }
        return year;
    }

    @Override
    public boolean checkAppEnabled() {
        this.lasterror = null;
        Parametros parametros = getByKey("FECHA_CADUCIDAD");
        if (parametros == null) {
            if(lasterror == null) {
                lasterror = "No se encuentra el parametro";
            }
            return false;
        }
        String dateParam;
        try {
            dateParam = parametros.getValor();
        } catch (NumberFormatException ex) {
            lasterror = "No se pudo obtener el año actual de la eleccion, revise con el administrador este dato";
            return false;
        }
        lasterror = Common.isAppEnabled(dateParam);
        return this.lasterror == null;
    }
}
