package com.dotech.intenciondevoto.db.serviceimpl;

import android.content.Context;
import android.util.Log;

import com.dotech.intenciondevoto.db.DaoImpl;
import com.dotech.intenciondevoto.db.service.IUsuarioService;
import com.dotech.intenciondevoto.db.tables.IntencionCiudadano;
import com.dotech.intenciondevoto.db.tables.Usuario;
import com.dotech.intenciondevoto.db.tables.UsuarioCandidatos;
import com.dotech.intenciondevoto.db.tables.Vivienda;
import com.j256.ormlite.stmt.QueryBuilder;
import com.j256.ormlite.stmt.Where;

import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

public class UsuarioCandidatosServiceImpl extends DBServiceImpl<UsuarioCandidatos> {

    public UsuarioCandidatosServiceImpl(Context context) {
        super(context, UsuarioCandidatos.class);
    }

    public UsuarioCandidatos getIdCandidatoByIdCargo(int idCargo) {
        try {
            QueryBuilder<UsuarioCandidatos, ?> qb = daoImpl.getDao().queryBuilder();
            Where<UsuarioCandidatos, ?> where = qb.selectColumns("candidatoid", "nombreCandidato").where();
            where.eq("idcargo", idCargo);
            List<UsuarioCandidatos> cand = qb.query();
            if(cand != null && !cand.isEmpty()) {
                return cand.get(0);
            }
            return null;
        } catch (SQLException e) {
            Log.d(TAG, "getIdCiudadanos: ", e);
            lasterror = "No se pudo obtener las viviendas: " + e.getMessage();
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
            Log.d(TAG, "getIdCiudadanos: ", e);
            lasterror = "No se pudo obtener las viviendas: " + e.getMessage();
            return null;
        }
    }
}
