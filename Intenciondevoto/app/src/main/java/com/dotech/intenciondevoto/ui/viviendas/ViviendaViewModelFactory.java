package com.dotech.intenciondevoto.ui.viviendas;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.dotech.intenciondevoto.db.tables.Vivienda;

import java.util.List;

public class ViviendaViewModelFactory implements ViewModelProvider.Factory {
    private final List<Vivienda> viviendaList;
    private final boolean sync;


    public ViviendaViewModelFactory(List<Vivienda> viviendaList, boolean sync) {
        this.viviendaList = viviendaList;
        this.sync = sync;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        return (T) new ViviendasViewModel(viviendaList, sync);
    }
}