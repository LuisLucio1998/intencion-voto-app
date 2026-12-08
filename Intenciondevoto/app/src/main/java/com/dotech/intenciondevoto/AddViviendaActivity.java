package com.dotech.intenciondevoto;

import android.app.Activity;
import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ListAdapter;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.dotech.intenciondevoto.databinding.ActivityRegistroViviendaBinding; // Importante
import com.dotech.intenciondevoto.db.serviceimpl.EstadoServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.MunicipioServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.ViviendaServiceImpl;
import com.dotech.intenciondevoto.db.tables.Estado;
import com.dotech.intenciondevoto.db.tables.Municipio;
import com.dotech.intenciondevoto.db.tables.Vivienda;
import com.dotech.intenciondevoto.models.NetworkResult;
import com.dotech.intenciondevoto.network.QueryRequest;
import com.dotech.intenciondevoto.utils.Common;
import com.dotech.intenciondevoto.utils.GlobalVariables;
import com.dotech.intenciondevoto.utils.SingleShotLocationProvider;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

public class AddViviendaActivity extends AppCompatActivity {
    public static final String TAG = AddViviendaActivity.class.getName();

    private ActivityRegistroViviendaBinding binding;
    private Vivienda vivienda = null;

    // Servicios ORM
    private EstadoServiceImpl estadoService;
    private MunicipioServiceImpl municipioService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegistroViviendaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        // Inicializar servicios
        estadoService = new EstadoServiceImpl(this);
        municipioService = new MunicipioServiceImpl(this);
        setupSpinners();
        binding.btnRegistroVivienda.setOnClickListener(view -> {
            if (validarCampos()) {
                vivienda = buildViviendaFromUI();
                guardarVivienda();
            }
        });
    }

    private void setupSpinners() {
        List<Estado> listaEstados = estadoService.getAll();
        listaEstados.add(0, new Estado(0, "Seleccione un estado", "NA"));

        // Usamos la lista de objetos Estado directamente
        ArrayAdapter<Estado> adapterEstado = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, listaEstados);
        binding.actvEstado.setAdapter(adapterEstado);

        binding.actvEstado.setOnItemClickListener((parent, view, position, id) -> {
            // Casteamos directamente al objeto Estado
            Estado seleccionado = (Estado) parent.getItemAtPosition(position);
            actualizarMunicipios(seleccionado.getId());
        });
    }

    private void actualizarMunicipios(int idEstado) {
        List<Municipio> listaMunicipios;
        if (idEstado == 0) {
            listaMunicipios = new ArrayList<>();
        } else {
            listaMunicipios = municipioService.getByEstado(idEstado);
        }

        listaMunicipios.add(0, new Municipio(0, idEstado, "Seleccione un municipio"));

        // Usamos la lista de objetos Municipio directamente
        ArrayAdapter<Municipio> adapterMun = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, listaMunicipios);
        binding.actvMunicipio.setAdapter(adapterMun);

        // Mostramos el texto de la opción "Seleccione..."
        binding.actvMunicipio.setText(listaMunicipios.get(0).toString(), false);
    }
    private boolean validarCampos() {
        boolean isValid = true;

        if (getText(binding.etCalle).isEmpty()) {
            binding.tilCalle.setError("La calle es requerida");
            isValid = false;
        } else binding.tilCalle.setError(null);

        if (getText(binding.etNumero).isEmpty()) {
            binding.tilNumero.setError("Requerido");
            isValid = false;
        } else binding.tilNumero.setError(null);

        // Validación de Spinners (Evitar posición 0)
        if (binding.actvEstado.getText().toString().equals("Seleccione un estado")) {
            binding.tilEstado.setError("Seleccione un estado");
            isValid = false;
        } else binding.tilEstado.setError(null);

        if (binding.actvMunicipio.getText().toString().equals("Seleccione un municipio")) {
            binding.tilMunicipio.setError("Seleccione un municipio");
            isValid = false;
        } else binding.tilMunicipio.setError(null);

        return isValid;
    }

    private String getText(android.widget.EditText editText) {
        return Objects.requireNonNull(editText.getText()).toString().trim();
    }

    @NonNull
    private Vivienda buildViviendaFromUI() {
        Vivienda v = new Vivienda();
        v.setCalle(getText(binding.etCalle));
        v.setNumero(getText(binding.etNumero));
        v.setColonia(getText(binding.etColonia));
        v.setCodigopostal(getText(binding.etCP));
        // Guardamos el texto seleccionado en los spinners
        v.setMunicipio(binding.actvMunicipio.getText().toString());
        v.setEstado(binding.actvEstado.getText().toString());
        v.setUsuarioId(GlobalVariables.getUsuario().getId());
        v.setExternalId(1);
        v.setSincronizado(true);
        return v;
    }

    private void guardarVivienda() {
        showDialog();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            QueryRequest request = new QueryRequest();
            NetworkResult<Vivienda> result = request.addNuevaVivienda(vivienda);

            handler.post(() -> {
                hideDialog();
                if (result.isSuccess()) {
                    vivienda = result.getData();
                    ViviendaServiceImpl service = new ViviendaServiceImpl(this);
                    service.add(vivienda);

                    Common.createAlertDialog(this, "Éxito", "Registro guardado", (d, i) -> {
                        Intent data = new Intent();
                        data.putExtra("syncData", true);
                        setResult(Activity.RESULT_OK, data);

                        Intent intent = new Intent(this, RegistroCiudadanoActivity.class);
                        intent.putExtra("idVivienda", vivienda.getId());
                        startActivity(intent);
                        finish();
                    });
                } else {
                    Common.createAlertDialog(this, "Error", result.getError());
                }
            });
        });
    }


    @Override
    protected void onPostResume() {
        super.onPostResume();
        Common.showPopupProgressSpinner(this, true);
        SingleShotLocationProvider.requestSingleUpdate(this, location -> {
            Common.showPopupProgressSpinner(this, false);
            Geocoder geocoder = new Geocoder(this, Locale.getDefault());
            try {
                List<Address> addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1);
                if (addresses != null && !addresses.isEmpty()) {
                    Address addr = addresses.get(0);
                    binding.etCalle.setText(addr.getThoroughfare());
                    binding.etNumero.setText(addr.getSubThoroughfare());
                    binding.etColonia.setText(addr.getSubLocality());
                    binding.etCP.setText(addr.getPostalCode());

                    // Mapear Nombres de Geocoder a Objetos de Base de Datos
                    setDropdownValue(binding.actvEstado, addr.getAdminArea());
                    setDropdownValue(binding.actvMunicipio, addr.getLocality());
                }
            } catch (IOException e) {
                Common.logError(TAG, "Error Geocoder: " + e.getMessage());
            }
        });
    }

    private void setDropdownValue(@NonNull AutoCompleteTextView view, String value) {
        ListAdapter adapter = view.getAdapter();
        if (adapter == null || value == null) return;

        for (int i = 0; i < adapter.getCount(); i++) {
            Object item = adapter.getItem(i);
            // Comparamos el valor del GPS con el toString() del objeto (nombre)
            if (item.toString().equalsIgnoreCase(value)) {
                view.setText(item.toString(), false);

                if (view.getId() == binding.actvEstado.getId()) {
                    // Si es estado, obtenemos el ID del objeto real para filtrar municipios
                    actualizarMunicipios(((Estado) item).getId());
                }
                return;
            }
        }
        view.setText(adapter.getItem(0).toString(), false);
    }



    public void showDialog() {
        Common.showPopupProgressSpinner(this, true);
        binding.btnRegistroVivienda.setEnabled(false);
    }

    public void hideDialog() {
        Common.showPopupProgressSpinner(this, false);
        binding.btnRegistroVivienda.setEnabled(true);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}