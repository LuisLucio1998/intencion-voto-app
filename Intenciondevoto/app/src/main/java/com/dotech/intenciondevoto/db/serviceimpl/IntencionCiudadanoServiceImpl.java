package com.dotech.intenciondevoto.db.serviceimpl;

import android.content.Context;
import android.util.Log;

import com.dotech.intenciondevoto.RegistroCiudadanoActivity;
import com.dotech.intenciondevoto.db.service.ICiudadanoService;
import com.dotech.intenciondevoto.db.tables.Candidato;
import com.dotech.intenciondevoto.db.tables.Ciudadano;
import com.dotech.intenciondevoto.db.tables.IntencionCiudadano;
import com.dotech.intenciondevoto.db.tables.Vivienda;
import com.j256.ormlite.stmt.QueryBuilder;
import com.j256.ormlite.stmt.UpdateBuilder;
import com.j256.ormlite.stmt.Where;

import java.sql.SQLException;
import java.util.List;

public class IntencionCiudadanoServiceImpl extends DBServiceImpl<IntencionCiudadano>  {
    public IntencionCiudadanoServiceImpl(Context context) {
        super(context, IntencionCiudadano.class);
    }
    public List<IntencionCiudadano> getIntencionCiudanoByIdCiudadano(int idCiudadano){
        try {
            QueryBuilder<IntencionCiudadano, ?> qb = daoImpl.getDao().queryBuilder();
            Where<IntencionCiudadano, ?> where = qb.where();
            where.eq("idCiudadano", idCiudadano);
            return qb.query();
        } catch (SQLException e) {
            Log.d(TAG, "getIntencionCiudanoByIdCiudadano: ", e);
            lasterror = "No se pudo obtener este valor: " + e.getMessage();
            return null;
        }
    }

    public boolean actualizarIntencion(int idCiudadano, List<RegistroCiudadanoActivity.CandidatosObject> candidatos) {
        try {
            for (RegistroCiudadanoActivity.CandidatosObject candidato : candidatos) {
                UpdateBuilder<IntencionCiudadano, Object> updateBuilder = daoImpl.getDao().updateBuilder();
                updateBuilder.where().eq("idCiudadano", idCiudadano)
                        .and().eq("idCargo", candidato.getIdCargo());
                updateBuilder.updateColumnValue("intencionVoto", "Si");
                updateBuilder.updateColumnValue("promovido", candidato.isPromovido() ? "Si" : "No");
                updateBuilder.updateColumnValue("nombreCandidato", candidato.getNombre());
                updateBuilder.update();
            }
            return true;
        } catch (SQLException e) {
            Log.d(TAG, "setViviendaSync: ", e);
            lasterror = "No se pudo guardar el estatus de sincronizacion en esta vivienda: " + e.getMessage();
            return false;
        }
    }
}
