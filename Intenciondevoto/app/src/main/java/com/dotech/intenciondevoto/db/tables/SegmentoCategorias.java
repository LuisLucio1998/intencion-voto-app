package com.dotech.intenciondevoto.db.tables;

import android.util.Log;

import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@DatabaseTable(tableName = "ctSegmentoCategorias")

public class SegmentoCategorias {
    public static final String TAG = SegmentoCategorias.class.getName();
    @DatabaseField(id = true)
    private int id;
    @DatabaseField()
    private String descripcion;
    @DatabaseField()
    private int year;

    public static List<SegmentoCategorias> resulsetToSegmentoCategorias(ResultSet resultSet) {
        ResulSetMapping<SegmentoCategorias> mapping = new ResulSetMapping<>();
        SegmentoCategorias segmentoCategorias = new SegmentoCategorias();
        try {
            if(!resultSet.isBeforeFirst()) {
                return new ArrayList<>();
            }
        } catch (SQLException e) {
            Log.d(TAG, "resulsetToSegmentoCategorias: ",e);
            return null;
        }
        List<SegmentoCategorias> segmentoCategoriasList = mapping.resulsetConvert(segmentoCategorias,resultSet);
        if(segmentoCategoriasList == null || segmentoCategoriasList.isEmpty()) {
            return null;
        }
        return segmentoCategoriasList;
    }

    public int getId() {
        return id;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public int getYear() {
        return year;
    }
}
