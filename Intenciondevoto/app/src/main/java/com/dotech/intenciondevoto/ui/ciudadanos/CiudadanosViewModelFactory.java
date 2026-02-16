package com.dotech.intenciondevoto.ui.ciudadanos;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.dotech.intenciondevoto.db.tables.Vivienda;
import com.dotech.intenciondevoto.recyclerviews.listado_ciudadano.CiudadanoItem;

import java.util.List;

public class CiudadanosViewModelFactory implements ViewModelProvider.Factory {
    private final List<CiudadanoItem> ciudadanoItemList;
    private final boolean sync;


    public CiudadanosViewModelFactory(List<CiudadanoItem> ciudadanoItemList, boolean sync) {
        this.ciudadanoItemList = ciudadanoItemList;
        this.sync = sync;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        return (T) new CiudadanosViewModel(ciudadanoItemList, sync);
    }
}