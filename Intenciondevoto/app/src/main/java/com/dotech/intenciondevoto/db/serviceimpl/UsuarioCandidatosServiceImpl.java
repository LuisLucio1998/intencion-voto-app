package com.dotech.intenciondevoto.db.serviceimpl;

import android.content.Context;
import android.util.Log;

import com.dotech.intenciondevoto.db.tables.UsuarioCandidatos;
import com.dotech.intenciondevoto.utils.Common;
import com.j256.ormlite.stmt.QueryBuilder;
import com.j256.ormlite.stmt.Where;

import java.sql.SQLException;
import java.util.List;

public class UsuarioCandidatosServiceImpl extends DBServiceImpl<UsuarioCandidatos> {

    public UsuarioCandidatosServiceImpl(Context context) {
        super(context, UsuarioCandidatos.class);
    }

    public UsuarioCandidatos getIdCandidatoByIdCargo(int idCargo) {
        try {
            QueryBuilder<UsuarioCandidatos, ?> qb = daoImpl.getDao().queryBuilder();
            Where<UsuarioCandidatos, ?> where = qb.selectColumns("idCandidato", "nombrecandidato").where();
            where.eq("idcargo", idCargo);
            List<UsuarioCandidatos> cand = qb.query();
            if(cand != null && !cand.isEmpty()) {
                return cand.get(0);
            }
            return null;
        } catch (SQLException e) {
            Common.logInfo(TAG, "getIdCiudadanos: ", e);
            saveLastErrorDB("No se pudo obtener las viviendas: " + e.getMessage());
            return null;
        }
    }
    public UsuarioCandidatos getCandidatoByIdCargo(int idCargo) {
        try {
            QueryBuilder<UsuarioCandidatos, ?> qb = daoImpl.getDao().queryBuilder();
            Where<UsuarioCandidatos, ?> where = qb.where();
            where.eq("idcargo", idCargo);
            List<UsuarioCandidatos> cand = qb.query();
            if(cand != null && !cand.isEmpty()) {
                return cand.get(0);
            }
            return null;
        } catch (SQLException e) {
            Common.logInfo(TAG, "getIdCiudadanos: ", e);
            saveLastErrorDB("No se pudo obtener las viviendas: " + e.getMessage());
            return null;
        }
    }
}
