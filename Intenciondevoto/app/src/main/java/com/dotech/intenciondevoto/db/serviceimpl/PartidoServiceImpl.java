package com.dotech.intenciondevoto.db.serviceimpl;

import android.content.Context;
import android.util.Log;

import com.dotech.intenciondevoto.db.service.ICiudadanoService;
import com.dotech.intenciondevoto.db.service.IPartidoService;
import com.dotech.intenciondevoto.db.tables.Ciudadano;
import com.dotech.intenciondevoto.db.tables.Partido;
import com.j256.ormlite.stmt.QueryBuilder;
import com.j256.ormlite.stmt.Where;

import java.sql.SQLException;
import java.util.List;

public class PartidoServiceImpl extends DBServiceImpl<Partido> implements IPartidoService {
    public PartidoServiceImpl(Context context) {
        super(context, Partido.class);
    }

}
