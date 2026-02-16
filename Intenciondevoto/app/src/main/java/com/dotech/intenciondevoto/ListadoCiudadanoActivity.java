package com.dotech.intenciondevoto;

import static com.dotech.intenciondevoto.utils.Common.checkConnectInternet;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dotech.intenciondevoto.db.serviceimpl.CiudadanoServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.IntencionCiudadanoServiceImpl;
import com.dotech.intenciondevoto.db.tables.Ciudadano;
import com.dotech.intenciondevoto.db.tables.IntencionCiudadano;
import com.dotech.intenciondevoto.recyclerviews.AccionClickListener;
import com.dotech.intenciondevoto.recyclerviews.listado_ciudadano.CiudadanoItem;
import com.dotech.intenciondevoto.recyclerviews.listado_ciudadano.ListCiudadanoRecyclerAdapter;
import com.dotech.intenciondevoto.utils.Common;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class ListadoCiudadanoActivity extends AppCompatActivity implements AccionClickListener<CiudadanoItem> {
    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listado_ciudadano);
        int idVivienda = getIntent().getIntExtra("idVivienda", -1);
        recyclerView = findViewById(R.id.listRecycler);
        setRecyclerView(idVivienda);
        FloatingActionButton fabAddCiudadano = findViewById(R.id.fabAddCiudadano);
        fabAddCiudadano.setOnClickListener(view -> {
            if (!checkConnectInternet(this)) {
                Common.createAlertDialog(this, "Aviso", "Se necesita conexión a internet para agregar un ciudadano");
                return;
            }
            Intent intent = new Intent();
            intent.putExtra("syncData", true);
            setResult(Activity.RESULT_OK, intent);
            intent = new Intent(this, RegistroCiudadanoActivity.class);
            intent.putExtra("idVivienda", idVivienda);
            startActivity(intent);
            finish();
        });
    }

    private void setRecyclerView(int idVivienda) {
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(linearLayoutManager);
        ListCiudadanoRecyclerAdapter mAdapter = new ListCiudadanoRecyclerAdapter(this, getCiudadanoItems(idVivienda), this);
        recyclerView.setAdapter(mAdapter);
        DividerItemDecoration dividerItemDecoration = new DividerItemDecoration(recyclerView.getContext(),
                linearLayoutManager.getOrientation());
        recyclerView.addItemDecoration(dividerItemDecoration);
    }

    @NonNull
    private List<CiudadanoItem> getCiudadanoItems(int idVivienda) {
        CiudadanoServiceImpl ciudadanoService = new CiudadanoServiceImpl(this);
        IntencionCiudadanoServiceImpl intencionCiudadanoService = new IntencionCiudadanoServiceImpl(this);
        List<IntencionCiudadano> intCiudadanoList = intencionCiudadanoService.getAll();
        List<CiudadanoItem> ciudadanoList = new ArrayList<>();
        for (Ciudadano ciudadano : ciudadanoService.getCiudadanosByIdVivienda(idVivienda)) {
            CiudadanoItem item = new CiudadanoItem();
            item.setNombre(ciudadano.getNombre());
            item.setApellido(ciudadano.getApellido());
            item.setEdad(ciudadano.getEdad());
            item.setIne(ciudadano.getIne());
            item.setSexo(ciudadano.getSexo());
            item.setCorreoelectronico(ciudadano.getCorreoelectronico());
            item.setTelefono(ciudadano.getTelefono());
            CiudadanoItem.IntencionItem[] hashMap =
                    intCiudadanoList.stream()
                            .filter(ic -> ic.getIdCiudadano() == ciudadano.getId())
                            .map(ic ->
                                    new CiudadanoItem.IntencionItem(ic.getNombreCargo(),
                                            ic.getIntencionVoto(), ic.getPromovido())).toArray(CiudadanoItem.IntencionItem[]::new);
            item.setIntencionesVotos(hashMap);
            item.setIdCiudadano(ciudadano.getId());
            item.setIdVivienda(idVivienda);
            ciudadanoList.add(item);
        }
        return ciudadanoList;
    }

    @Override
    public void onClickAction(CiudadanoItem menu) {
        Intent intent = new Intent(this, RegistroCiudadanoActivity.class);
        intent.putExtra("idCiudadano", menu.getIdCiudadano());
        intent.putExtra("idVivienda", menu.getIdVivienda());
        startActivity(intent);
        finish();
    }
}