package com.dotech.intenciondevoto.db.serviceimpl;

import android.content.Context;

import com.dotech.intenciondevoto.db.tables.Candidato;
import com.dotech.intenciondevoto.db.tables.Distrito;

public class DistritoServiceImpl extends DBServiceImpl<Distrito> {
    public DistritoServiceImpl(Context context) {
        super(context, Distrito.class);
    }

}
