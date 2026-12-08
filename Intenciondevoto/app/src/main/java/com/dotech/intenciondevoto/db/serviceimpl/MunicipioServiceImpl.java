package com.dotech.intenciondevoto.db.serviceimpl;

import android.content.Context;

import com.dotech.intenciondevoto.db.tables.Candidato;
import com.dotech.intenciondevoto.db.tables.Municipio;
import com.dotech.intenciondevoto.utils.Common;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MunicipioServiceImpl extends DBServiceImpl<Municipio> {
    public MunicipioServiceImpl(Context context) {
        super(context, Municipio.class);
    }

    public List<Municipio> getByEstado(int idEstado) {
        try {
            return daoImpl.getDao().queryBuilder().where().eq("idestado", idEstado).query();
        } catch (SQLException e) {
            Common.logError(TAG, "getByEstado: " + e);
            lasterrorDB = "No se obtener los municipios: " + e.getMessage();
            return new ArrayList<>();
        }
    }
}
