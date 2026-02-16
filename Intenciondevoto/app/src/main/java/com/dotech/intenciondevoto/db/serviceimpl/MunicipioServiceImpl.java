package com.dotech.intenciondevoto.db.serviceimpl;

import android.content.Context;

import com.dotech.intenciondevoto.db.tables.Candidato;
import com.dotech.intenciondevoto.db.tables.Municipio;

public class MunicipioServiceImpl extends DBServiceImpl<Municipio> {
    public MunicipioServiceImpl(Context context) {
        super(context, Municipio.class);
    }

}
