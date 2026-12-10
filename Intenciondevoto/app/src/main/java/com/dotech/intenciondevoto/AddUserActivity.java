package com.dotech.intenciondevoto;

import static com.dotech.intenciondevoto.utils.Common.isValidEmail;
import static com.dotech.intenciondevoto.utils.Common.showPopupProgressSpinner;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.dotech.intenciondevoto.components.ComponentsViews;
import com.dotech.intenciondevoto.databinding.ActivityAddUserBinding;
import com.dotech.intenciondevoto.db.serviceimpl.CatalogosServiceImpl;
import com.dotech.intenciondevoto.db.tables.Candidato;
import com.dotech.intenciondevoto.db.tables.Cargo;
import com.dotech.intenciondevoto.db.tables.Estado;
import com.dotech.intenciondevoto.db.tables.Municipio;
import com.dotech.intenciondevoto.db.tables.Usuario;
import com.dotech.intenciondevoto.models.NetworkResult;
import com.dotech.intenciondevoto.network.QueryRequest;
import com.dotech.intenciondevoto.utils.Common;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddUserActivity extends AppCompatActivity {
    private int idEstado = 0;
    private CatalogosServiceImpl catalogosService;
    private int idMunicipio = 0;
    String msgCand = null;
    private ActivityAddUserBinding binding;

    private final List<Integer> integerList = new ArrayList<>();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddUserBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        catalogosService = new CatalogosServiceImpl(this);
        setSupportActionBar(binding.toolbar);
        initViews();
        setupEvents();
    }

    private void initViews() {
        // Llenar Estados
        List<Estado> estadoList = catalogosService.getEstadoService().getAll();
        ArrayAdapter<Estado> estadoAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, estadoList);
        binding.acEstado.setAdapter(estadoAdapter);
        // Llenar Checkboxes de Cargos
        List<Cargo> cargosList = catalogosService.getCargoService().getAll();
        for (Cargo cargo : cargosList) {
            MaterialCheckBox checkBox = new MaterialCheckBox(this);
            checkBox.setText(cargo.getDescripcion());
            checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    if (!integerList.contains(cargo.getId())) integerList.add(cargo.getId());
                } else {
                    integerList.remove((Object) cargo.getId());
                }
            });
            binding.containerCargos.addView(checkBox);
        }
    }

    private void setupEvents() {
        binding.acEstado.setOnItemClickListener((parent, view, position, id) -> {
            Estado selected = (Estado) parent.getItemAtPosition(position);
            idEstado = selected.getId();
            getMunicipios();
        });
        binding.acMunicipio.setOnItemClickListener((parent, view, position, id) -> {
            Municipio selected = (Municipio) parent.getItemAtPosition(position);
            idMunicipio = selected.getId();
        });
        binding.btnEnviarRegistro.setOnClickListener(v -> handleRegistration());
    }

    public void hideDialog() {
        showPopupProgressSpinner(this, false);
        binding.btnEnviarRegistro.setEnabled(true);
    }

    public void showDialog() {
        showPopupProgressSpinner(this, true);
        binding.btnEnviarRegistro.setEnabled(false);
    }

    private void handleRegistration() {
        if (!validarCampos()) return;
        Usuario usuario = new Usuario();
        usuario.setNombre(Objects.requireNonNull(binding.etNombre.getText()).toString());
        usuario.setApellido(Objects.requireNonNull(binding.etApellido.getText()).toString());
        usuario.setTelefono(Objects.requireNonNull(binding.etTelefono.getText()).toString());
        usuario.setCorreo(Objects.requireNonNull(binding.etCorreo.getText()).toString());
        usuario.setCoordinadornombre(Objects.requireNonNull(binding.etNombreCoordinador.getText()).toString());
        usuario.setCoordinadorapellido(Objects.requireNonNull(binding.etApellidoCoordinador.getText()).toString());
        usuario.setEstadoId(idEstado);
        usuario.setMunicipioId(idMunicipio);
        usuario.setDistrito(Integer.parseInt(Objects.requireNonNull(binding.etDistrito.getText()).toString()));

        String cargoStr = integerList.isEmpty() ? "false" : "true"; // Adaptar según lógica previa TODO: arreglar

        enviarAlServidor(usuario, cargoStr);
    }

    private void enviarAlServidor(Usuario usuario, String cargoStr) {
        // Lógica para enviar al servidor
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());
        executor.execute(() -> {
            QueryRequest request = new QueryRequest();
            NetworkResult<List<Candidato>> candidatosResult = request.getCandidatosByEstado(idEstado, idMunicipio, usuario.getDistrito(), integerList);
            if (!candidatosResult.isSuccess()) {
                msgCand = "candidatos by estado error: " + candidatosResult.getError();
            } else {
                if (!candidatosResult.getData().isEmpty()) {
                    if (catalogosService.getCandidatoService().addAll(candidatosResult.getData()) != -1) {
                        msgCand = "Error al persistir candidatos by estado en la base de datos local";
                    }
                } else {
                    msgCand = "No se encontraron candidatos en este distrito";
                }
            }
            if (msgCand == null) {
                handler.post(() -> {
                    hideDialog();
                    Intent intent = new Intent(this, AddUserCandidatosActivity.class);
                    intent.putExtra("usuarioData", usuario);
                    intent.putExtra("cargos", cargoStr);
                    startActivity(intent);
                });
            } else {
                handler.post(() -> {
                    Common.createAlertDialog(this, "Aviso", msgCand);
                    hideDialog();
                });
            }
        });
    }

    private boolean validarCampos() {
        boolean valid = true;
        if (Objects.requireNonNull(binding.etNombre.getText()).toString().isEmpty()) {
            binding.tilNombre.setError("Campo requerido");
            valid = false;
        } else {
            binding.tilNombre.setError(null);
        }
        if (Objects.requireNonNull(binding.etApellido.getText()).toString().isEmpty()) {
            binding.tilApellido.setError("Campo requerido");
            valid = false;
        } else {
            binding.tilApellido.setError(null);
        }
        if (Objects.requireNonNull(binding.etTelefono.getText()).length() != 10) {
            binding.tilTelefono.setError("Deben ser 10 dígitos");
            valid = false;
        } else {
            binding.tilTelefono.setError(null);
        }
        if (!isValidEmail(Objects.requireNonNull(binding.etCorreo.getText()).toString())) {
            binding.tilCorreo.setError("Email inválido");
            valid = false;
        } else {
            binding.tilCorreo.setError(null);
        }
        if (Objects.requireNonNull(binding.etNombreCoordinador.getText()).toString().isEmpty()) {
            binding.tilNombreCoordinador.setError("Campo requerido");
            valid = false;
        } else {
            binding.tilNombreCoordinador.setError(null);
        }
        if (Objects.requireNonNull(binding.etApellidoCoordinador.getText()).toString().isEmpty()) {
            binding.tilApellidoCoordinador.setError("Campo requerido");
            valid = false;
        } else {
            binding.tilApellidoCoordinador.setError(null);
        }
        if (idEstado == 0) {
            Toast.makeText(this, "Seleccione un estado", Toast.LENGTH_SHORT).show();
            valid = false;
        }
        if (idMunicipio == 0) {
            Toast.makeText(this, "Seleccione un municipio", Toast.LENGTH_SHORT).show();
            valid = false;
        }
        if (Objects.requireNonNull(binding.etDistrito.getText()).toString().isEmpty()) {
            binding.tilDistrito.setError("Campo requerido");
            valid = false;
        } else {
            binding.tilDistrito.setError(null);
        }
        if (integerList.isEmpty()) {
            Toast.makeText(this, "Seleccione al menos un cargo", Toast.LENGTH_SHORT).show();
            valid = false;
        }
        return valid;
    }

    private void getMunicipios() {
        showDialog();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());
        executor.execute(() -> {
            QueryRequest request = new QueryRequest();
            NetworkResult<List<Municipio>> municipioResp = request.getMunicipios(idEstado);
            handler.post(() -> {
                hideDialog();
                if (!municipioResp.isSuccess()) {
                    Common.logInfo("getMunicipios", "getMunicipios: " + municipioResp.getError());
                    Common.createAlertDialog(this, "Aviso", "No se pudo obtener los municipios del estado: ");
                    return;
                }
                List<Municipio> municipioList = municipioResp.getData();
                ArrayAdapter<Municipio> municipioArrayAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, municipioList);
                binding.acMunicipio.setAdapter(municipioArrayAdapter);
            });
        });
    }
}