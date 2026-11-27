package com.dotech.intenciondevoto;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.dotech.intenciondevoto.databinding.ActivitySegmentosBinding;
import com.dotech.intenciondevoto.db.serviceimpl.ParametrosServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.SegmentoServiceImpl;
import com.dotech.intenciondevoto.db.tables.SegmentoCategorias;
import com.dotech.intenciondevoto.models.NetworkResult;
import com.dotech.intenciondevoto.network.QueryRequest;
import com.dotech.intenciondevoto.recyclerviews.SegmentosAdapter;
import com.dotech.intenciondevoto.utils.Common;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

public class SegmentosActivity extends AppCompatActivity implements SegmentosAdapter.OnSegmentoClickListener {
    private ActivitySegmentosBinding binding;
    private SegmentosAdapter adapter;
    private List<SegmentoCategorias> segmentoList = new ArrayList<>();
    private QueryRequest queryRequest;
    int year = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySegmentosBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ParametrosServiceImpl parametrosService = new ParametrosServiceImpl(this);
        year = parametrosService.getYear();
        queryRequest = new QueryRequest();
        setupUI();
        loadSegmentos();
    }

    private void setupUI() {

        binding.rvSegmentos.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SegmentosAdapter(segmentoList, this);
        binding.rvSegmentos.setAdapter(adapter);

        binding.fabAddSegmento.setOnClickListener(v -> showSegmentoDialog(null));
    }

    @SuppressLint("NotifyDataSetChanged")
    private void loadSegmentos() {
        // Asumiendo que tu endpoint en NestJS es /segmentos
        Common.showPopupProgressSpinner(this, true);
        new Thread(() -> {
            NetworkResult<List<SegmentoCategorias>> result = queryRequest.syncSegmentos(year);
            runOnUiThread(() -> {
                Common.showPopupProgressSpinner(this, false);
                if (result.isSuccess()) {
                    segmentoList.clear();
                    segmentoList.addAll(result.getData());
                    adapter.notifyDataSetChanged();
                } else {
                    Common.logError("SegmentosActivity", "Error al cargar segmentos: " + result.getError());
                    Common.createAlertDialog(this, "Error", "Error los segmentos, intente más tarde", (dialogInterface, i) -> finish());
                }
            });
        }).start();
    }

    private void showSegmentoDialog(SegmentoCategorias segmentoExistente) {
        boolean isEdit = segmentoExistente != null;
        EditText input = new EditText(this);
        if (isEdit) input.setText(segmentoExistente.getDescripcion());
        new MaterialAlertDialogBuilder(this)
                .setTitle(isEdit ? "Editar Segmento" : "Nuevo Segmento")
                .setView(input)
                .setPositiveButton("Guardar", (d, w) -> {
                    String nombre = input.getText().toString().trim();
                    if (nombre.isEmpty()) {
                        Toast.makeText(this, "La descripción es requerida", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    // Creamos un objeto nuevo o usamos el existente
                    SegmentoCategorias segmento = isEdit ? segmentoExistente : new SegmentoCategorias();
                    segmento.setDescripcion(nombre);
                    segmento.setYear(year);

                    // Si es nuevo, el ID será 0 o el valor por defecto,
                    // lo que le indica a NestJS que debe crear uno nuevo.
                    saveSegmento(segmento);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void saveSegmento(SegmentoCategorias segmento) {
        // 1. Mostrar indicador de carga
        Common.showPopupProgressSpinner(this, true);
        new Thread(() -> {
            try {
                // 2. Convertir objeto a JSON
                String jsonBody = new com.google.gson.Gson().toJson(segmento);
                // 3. Ejecutar la petición (Upsert)
                // Tu métosdo queryRequest.saveSegmento ya debe estar preparado para recibir este JSON
                NetworkResult<SegmentoCategorias> result = queryRequest.saveSegmento(jsonBody);
                runOnUiThread(() -> {
                    Common.showPopupProgressSpinner(this, false);
                    if (result.isSuccess()) {
                        String msg = (segmento.getId() > 0) ? "Actualizado correctamente" : "Creado correctamente";
                        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                        // 4. Refrescar la lista
                        SegmentoServiceImpl segmentoService = new SegmentoServiceImpl(this);
                        segmentoService.add(result.getData());
                        loadSegmentos();
                    } else {
                        Toast.makeText(this, "Error: " + result.getError(), Toast.LENGTH_LONG).show();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Common.showPopupProgressSpinner(this, false);
                    Toast.makeText(this, "Error inesperado: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }
    @Override
    public void onEdit(SegmentoCategorias segmento) {
        showSegmentoDialog(segmento);
    }

    @Override
    public void onDelete(SegmentoCategorias segmento) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Eliminar")
                .setMessage("¿Desea borrar " + segmento.getDescripcion() + "?")
                .setPositiveButton("Sí", (d, w) -> {
                    // Lógica para DELETE en el servidor
                })
                .setNegativeButton("No", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}