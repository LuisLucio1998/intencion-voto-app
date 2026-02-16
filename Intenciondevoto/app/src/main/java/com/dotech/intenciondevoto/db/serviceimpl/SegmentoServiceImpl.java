package com.dotech.intenciondevoto.db.serviceimpl;

import android.content.Context;

import com.dotech.intenciondevoto.db.tables.Cargo;
import com.dotech.intenciondevoto.db.tables.SegmentoCategorias;

public class SegmentoServiceImpl extends DBServiceImpl<SegmentoCategorias> {
    public SegmentoServiceImpl(Context context) {
        super(context, SegmentoCategorias.class);
    }

}
