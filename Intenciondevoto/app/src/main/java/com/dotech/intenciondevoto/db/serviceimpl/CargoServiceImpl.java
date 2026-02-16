package com.dotech.intenciondevoto.db.serviceimpl;

import android.content.Context;

import com.dotech.intenciondevoto.db.service.IPartidoService;
import com.dotech.intenciondevoto.db.tables.Cargo;
import com.dotech.intenciondevoto.db.tables.Partido;

public class CargoServiceImpl extends DBServiceImpl<Cargo> {
    public CargoServiceImpl(Context context) {
        super(context, Cargo.class);
    }

}
