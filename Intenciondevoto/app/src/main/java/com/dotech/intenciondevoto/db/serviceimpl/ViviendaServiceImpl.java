package com.dotech.intenciondevoto.db.serviceimpl;

import android.content.Context;
import android.util.Log;

import com.dotech.intenciondevoto.db.DaoImpl;
import com.dotech.intenciondevoto.db.service.IViviendaService;
import com.dotech.intenciondevoto.db.tables.Vivienda;
import com.dotech.intenciondevoto.utils.Common;
import com.j256.ormlite.stmt.QueryBuilder;
import com.j256.ormlite.stmt.UpdateBuilder;
import com.j256.ormlite.stmt.Where;

import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

public class ViviendaServiceImpl extends DBServiceImpl<Vivienda> implements IViviendaService {
    private final DaoImpl<Vivienda> viviendaDao;

    public ViviendaServiceImpl(Context context) {
        super(context, Vivienda.class);
        viviendaDao = daoImpl;
    }

    @Override
    public List<Vivienda> getViviendasSinSincronizar() {
        try {
            QueryBuilder<Vivienda, ?> qb = viviendaDao.getDao().queryBuilder();
            Where<Vivienda, ?> where = qb.where();
            where.eq("sincronizado", false);
            return qb.query();
        } catch (SQLException e) {
            Common.logInfo(TAG, "getViviendasSinSincronizar: "+ e.getMessage());
            saveLastErrorDB("No se pudo obtener la sincronizacion de la vivienda: " + e.getMessage());
            return null;
        }
    }

    @Override
    public boolean setViviendaSync(int idVivienda) {
        try {
            UpdateBuilder<Vivienda, Object> updateBuilder = viviendaDao.getDao().updateBuilder();
            updateBuilder.where().eq("id", idVivienda);
            updateBuilder.updateColumnValue("sincronizado", true);
            updateBuilder.update();
            return true;
        } catch (SQLException e) {
            Common.logInfo(TAG, "setViviendaSync: "+ e.getMessage());
            saveLastErrorDB("No se pudo guardar el estatus de sincronizacion en esta vivienda: " + e.getMessage());
            return false;
        }
    }

    @Override
    public long getNumeroCiudadanos() {
        try {
            return viviendaDao.getDao().queryRawValue("select SUM(personas) from ctVivienda");
        } catch (SQLException e) {
            Common.logInfo(TAG, "getNumeroCiudadanos: "+ e.getMessage());
            saveLastErrorDB("No se pudo obtener el num de ciudadanos: " + e.getMessage());
            return -1;
        }
    }

    @Override
    public String getIdViviendas() {
        try {
            return viviendaDao.getDao().queryBuilder().selectColumns("id").query().stream().map(vivienda ->
                    (CharSequence) (vivienda.getId() + "")).collect(Collectors.joining(","));
        } catch (SQLException e) {
            Common.logInfo(TAG, "getIdViviendas: "+ e.getMessage());
            saveLastErrorDB("No se pudo obtener el num de ciudadanos: " + e.getMessage());
            return "";
        }
    }

    @Override
    public boolean addNumPersonas(int viviendaId) {

        try {
            long personas = viviendaDao.getDao().queryRawValue("select personas from ctVivienda where id = " + viviendaId);
            personas++;
            UpdateBuilder<Vivienda, Object> updateBuilder = viviendaDao.getDao().updateBuilder();
            updateBuilder.where().eq("id", viviendaId);
            updateBuilder.updateColumnValue("personas", personas);
            return updateBuilder.update() > 0;
        } catch (SQLException e) {
            Common.logInfo(TAG, "addNumPersonas: " + e.getMessage());
            saveLastErrorDB("No se pudo agregar la persona: " + e.getMessage());
            return false;
        }
    }
}
