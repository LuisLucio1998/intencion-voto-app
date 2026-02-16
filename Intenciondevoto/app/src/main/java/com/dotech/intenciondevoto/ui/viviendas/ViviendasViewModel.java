package com.dotech.intenciondevoto.ui.viviendas;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.dotech.intenciondevoto.db.tables.Vivienda;

import java.util.List;

public class ViviendasViewModel extends ViewModel {

    private final MutableLiveData<List<Vivienda>> mViviendaList;
    private final MutableLiveData<Boolean> syncDataToNetwork;
    public ViviendasViewModel(List<Vivienda> viviendaList, boolean sync) {
        mViviendaList = new MutableLiveData<>();
        mViviendaList.setValue(viviendaList);
        syncDataToNetwork = new MutableLiveData<>();
        syncDataToNetwork.setValue(sync);
    }

    public MutableLiveData<List<Vivienda>> getmViviendaList() {
        return mViviendaList;
    }

    public void addMutableData(List<Vivienda> list) {
        mViviendaList.setValue(list);
    }

    public MutableLiveData<Boolean> getSyncDataToNetwork() {
        return syncDataToNetwork;
    }

    public void setSyncDataToNetwork(boolean syncDataToNetwork) {
        this.syncDataToNetwork.setValue(syncDataToNetwork);
    }
}