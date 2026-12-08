package com.dotech.intenciondevoto.db.serviceimpl;

import android.content.Context;
import android.util.Log;

import com.dotech.intenciondevoto.RegistroCiudadanoActivity;
import com.dotech.intenciondevoto.db.tables.CiudadanoIntencion;
import com.dotech.intenciondevoto.utils.Common;
import com.j256.ormlite.stmt.QueryBuilder;
import com.j256.ormlite.stmt.UpdateBuilder;
import com.j256.ormlite.stmt.Where;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class IntencionCiudadanoServiceImpl extends DBServiceImpl<CiudadanoIntencion> {
    public IntencionCiudadanoServiceImpl(Context context) {
        super(context, CiudadanoIntencion.class);
    }

    public List<CiudadanoIntencion> getIntencionCiudanoByIdCiudadano(int idCiudadano) {
        try {
            QueryBuilder<CiudadanoIntencion, ?> qb = daoImpl.getDao().queryBuilder();
            Where<CiudadanoIntencion, ?> where = qb.where();
            where.eq("idciudadano", idCiudadano);
            return qb.query();
        } catch (SQLException e) {
            Common.logInfo(TAG, "getIntencionCiudanoByIdCiudadano: ", e);
            saveLastErrorDB("No se pudo obtener este valor: " + e.getMessage());
            return null;
        }
    }

    public boolean actualizarIntencion(int idCiudadano, List<RegistroCiudadanoActivity.CandidatosObject> candidatos) {
        try {
            for (RegistroCiudadanoActivity.CandidatosObject candidato : candidatos) {
                UpdateBuilder<CiudadanoIntencion, Object> updateBuilder = daoImpl.getDao().updateBuilder();
                updateBuilder.where().eq("idciudadano", idCiudadano)
                        .and().eq("idcargo", candidato.getIdCargo());
                updateBuilder.updateColumnValue("intencionvoto", "Si");
                updateBuilder.updateColumnValue("promovido", candidato.isPromovido() ? "Si" : "No");
                updateBuilder.updateColumnValue("nombrecandidato", candidato.getNombre());
                updateBuilder.update();
            }
            return true;
        } catch (SQLException e) {
            Common.logInfo(TAG, "setViviendaSync: ", e);
            saveLastErrorDB("No se pudo guardar el estatus de sincronizacion en esta vivienda: " + e.getMessage());
            return false;
        }
    }

    public List<CiudadanoIntencion> getIntencionesByCiudadanoIds(List<Integer> ids) {
        try {
            return daoImpl.getDao().queryBuilder().where().in("idCiudadano", ids).query();
        } catch (SQLException e) {
            return new ArrayList<>();
        }
    }
}
