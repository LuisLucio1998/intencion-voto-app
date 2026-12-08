package com.dotech.intenciondevoto;

import static com.dotech.intenciondevoto.utils.Common.checkConnectInternet;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dotech.intenciondevoto.db.serviceimpl.CiudadanoServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.IntencionCiudadanoServiceImpl;
import com.dotech.intenciondevoto.db.tables.Ciudadano;
import com.dotech.intenciondevoto.db.tables.CiudadanoIntencion;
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
        TextView tvTitle = findViewById(R.id.tvTitle);
        String calle = getIntent().getStringExtra("calle");
        tvTitle.setText(calle);
    }

    private void setRecyclerView(int idVivienda) {
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(linearLayoutManager);
        ListCiudadanoRecyclerAdapter mAdapter = new ListCiudadanoRecyclerAdapter(this, getCiudadanoItems(idVivienda), this);
        recyclerView.setAdapter(mAdapter);
    }

    @NonNull
    private List<CiudadanoItem> getCiudadanoItems(int idVivienda) {
        CiudadanoServiceImpl ciudadanoService = new CiudadanoServiceImpl(this);
        IntencionCiudadanoServiceImpl intencionService = new IntencionCiudadanoServiceImpl(this);
        List<Ciudadano> ciudadanos = ciudadanoService.getCiudadanosByIdVivienda(idVivienda);
        if (ciudadanos.isEmpty()) return new ArrayList<>();
        List<Integer> idsCiudadanos = new ArrayList<>();
        for (Ciudadano c : ciudadanos) idsCiudadanos.add(c.getId());
        List<CiudadanoIntencion> todasLasIntenciones = intencionService.getIntencionesByCiudadanoIds(idsCiudadanos);
        // 4. Agrupar en memoria usando un Map (ID_Ciudadano -> Lista_de_sus_Intenciones)
        // Esto evita buscar en listas dentro del bucle
        java.util.Map<Integer, List<CiudadanoIntencion>> mapIntenciones = new java.util.HashMap<>();
        for (CiudadanoIntencion ci : todasLasIntenciones) {
            mapIntenciones.computeIfAbsent(ci.getIdCiudadano(), k -> new ArrayList<>()).add(ci);
        }
        List<CiudadanoItem> ciudadanoList = new ArrayList<>();
        for (Ciudadano ciudadano : ciudadanos) {
            CiudadanoItem item = new CiudadanoItem();
            item.setNombre(ciudadano.getNombre());
            item.setApellido(ciudadano.getApellido());
            item.setEdad(ciudadano.getEdad());
            item.setIne(ciudadano.getIne());
            item.setSexo(ciudadano.getSexo());
            item.setCorreoelectronico(ciudadano.getCorreoelectronico());
            item.setTelefono(ciudadano.getTelefono());
            item.setIdCiudadano(ciudadano.getId());
            item.setIdVivienda(idVivienda);
            List<CiudadanoIntencion> intencionsDelCiudadano = mapIntenciones.getOrDefault(ciudadano.getId(), new ArrayList<>());
            CiudadanoItem.IntencionItem[] itemsArray;
            if (intencionsDelCiudadano != null) {
                itemsArray = intencionsDelCiudadano.stream()
                        .map(ic -> new CiudadanoItem.IntencionItem(
                                ic.getNombreCargo(),
                                ic.getIntencionVoto(),
                                ic.getPromovido()))
                        .toArray(CiudadanoItem.IntencionItem[]::new);
            }
            else {
                itemsArray = new CiudadanoItem.IntencionItem[0];
                Common.logError(ListadoCiudadanoActivity.class.getName(), "setRecyclerView listado: err " + itemsArray.length);
            }
            item.setIntencionesVotos(itemsArray);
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