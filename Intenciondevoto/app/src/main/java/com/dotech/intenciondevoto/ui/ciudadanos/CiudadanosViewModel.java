package com.dotech.intenciondevoto.ui.ciudadanos;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.dotech.intenciondevoto.db.tables.Vivienda;
import com.dotech.intenciondevoto.recyclerviews.listado_ciudadano.CiudadanoItem;

import java.util.List;

public class CiudadanosViewModel extends ViewModel {

    private final MutableLiveData<List<CiudadanoItem>> mViviendaList;
    private final MutableLiveData<Boolean> syncDataToNetwork;
    public CiudadanosViewModel(List<CiudadanoItem> viviendaList, boolean sync) {
        mViviendaList = new MutableLiveData<>();
        mViviendaList.setValue(viviendaList);
        syncDataToNetwork = new MutableLiveData<>();
        syncDataToNetwork.setValue(sync);
    }

    public MutableLiveData<List<CiudadanoItem>> getmViviendaList() {
        return mViviendaList;
    }

    public void addMutableData(List<CiudadanoItem> list) {
        mViviendaList.setValue(list);
    }

    public MutableLiveData<Boolean> getSyncDataToNetwork() {
        return syncDataToNetwork;
    }

    public void setSyncDataToNetwork(boolean syncDataToNetwork) {
        this.syncDataToNetwork.setValue(syncDataToNetwork);
    }
}