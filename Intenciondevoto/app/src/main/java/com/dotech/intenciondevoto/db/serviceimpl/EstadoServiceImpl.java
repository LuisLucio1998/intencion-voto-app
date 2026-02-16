package com.dotech.intenciondevoto.db.serviceimpl;

import android.content.Context;

import com.dotech.intenciondevoto.db.tables.Candidato;
import com.dotech.intenciondevoto.db.tables.Estado;

public class EstadoServiceImpl extends DBServiceImpl<Estado> {
    public EstadoServiceImpl(Context context) {
        super(context, Estado.class);
    }

}
