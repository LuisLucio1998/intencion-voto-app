package com.dotech.intenciondevoto.db.serviceimpl;

import android.content.Context;
import android.util.Log;

import com.dotech.intenciondevoto.db.service.ICiudadanoService;
import com.dotech.intenciondevoto.db.tables.Ciudadano;
import com.dotech.intenciondevoto.utils.Common;
import com.j256.ormlite.stmt.QueryBuilder;
import com.j256.ormlite.stmt.Where;

import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

public class CiudadanoServiceImpl extends DBServiceImpl<Ciudadano> implements ICiudadanoService {
    public CiudadanoServiceImpl(Context context) {
        super(context, Ciudadano.class);
    }

    @Override
    public List<Ciudadano> getCiudadanosByIdVivienda(int idVivienda) {
        try {
            QueryBuilder<Ciudadano, ?> qb = daoImpl.getDao().queryBuilder();
            Where<Ciudadano, ?> where = qb.where();
            where.eq("viviendaid", idVivienda);
            return qb.query();
        } catch (SQLException e) {
            Common.logInfo(TAG, "getCiudadanosByIdVivienda: "+ e.getMessage());
            saveLastErrorDB("No se pudo obtener las viviendas: " + e.getMessage());
            return null;
        }
    }

    @Override
    public String getIdCiudadanos() {
        try {
            return daoImpl.getDao().queryBuilder().selectColumns("id").query().stream().map(c ->
                    (CharSequence) (c.getId() + "")).collect(Collectors.joining(","));
        } catch (SQLException e) {
            Common.logInfo(TAG, "getIdCiudadanos: ", e);
            saveLastErrorDB("No se pudo obtener las viviendas: " + e.getMessage());
            return "";
        }
    }

    public int getCountByVivienda(int idVivienda) {
        try {
            return (int) daoImpl.getDao().queryBuilder().where().eq("viviendaid", idVivienda).countOf();
        } catch (Exception e) {
            return 0;
        }
    }
}
