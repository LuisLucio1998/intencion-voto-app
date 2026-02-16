package com.dotech.intenciondevoto.db.serviceimpl;

import android.content.Context;
import android.util.Log;

import com.dotech.intenciondevoto.db.service.IPartidoService;
import com.dotech.intenciondevoto.db.tables.Candidato;
import com.dotech.intenciondevoto.db.tables.Partido;
import com.j256.ormlite.stmt.QueryBuilder;
import com.j256.ormlite.stmt.Where;

import java.sql.SQLException;
import java.util.List;

public class CandidatoServiceImpl extends DBServiceImpl<Candidato> {
    public CandidatoServiceImpl(Context context) {
        super(context, Candidato.class, "idCandidato");
    }

    public List<Candidato> getCandidatosByIdCargo(int idCargo) {
        try {
            QueryBuilder<Candidato, ?> qb = daoImpl.getDao().queryBuilder();
            Where<Candidato, ?> where = qb.where();
            where.eq("idCargo", idCargo);
            return qb.query();
        } catch (SQLException e) {
            Log.d(TAG, "getCandidatosByIdCargo: ", e);
            lasterror = "No se pudo obtener este valor: " + e.getMessage();
            return null;
        }
    }

    public List<Candidato> getCandidatosOtros(int idCargo, int idCandidatoPrincipal) {
        try {
            QueryBuilder<Candidato, ?> qb = daoImpl.getDao().queryBuilder();
            Where<Candidato, ?> where = qb.where();
            where.eq("idCargo", idCargo);
            where.and().not().eq("idCandidato", idCandidatoPrincipal);
            return qb.query();
        } catch (SQLException e) {
            Log.d(TAG, "getCandidatosByIdCargo: ", e);
            lasterror = "No se pudo obtener este valor: " + e.getMessage();
            return null;
        }
    }
}
