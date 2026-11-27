package com.dotech.intenciondevoto;

import static com.dotech.intenciondevoto.utils.Common.changeActionBarColor;
import static com.dotech.intenciondevoto.utils.Common.isValidEmail;
import static com.dotech.intenciondevoto.utils.Common.showPopupProgressSpinner;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.Log;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.dotech.intenciondevoto.components.ComponentsViews;
import com.dotech.intenciondevoto.components.CompontentResource;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddUserActivity extends AppCompatActivity {
    private MaterialButton btnEnviarRegistro;
    private int idEstado = 0;
    private ComponentsViews componentsViews;
    private CatalogosServiceImpl catalogosService;
    private List<Integer> integerList;
    private int idMunicipio = 0;
    String msgCand = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_user);
        integerList = new ArrayList<>();
        catalogosService = new CatalogosServiceImpl(this);
        changeActionBarColor(this, getSupportActionBar(), R.color.secondary);
        LinearLayout linearRegistros = findViewById(R.id.linearRegistros);
        btnEnviarRegistro = findViewById(R.id.btnEnviarRegistro);
        componentsViews = new ComponentsViews(this, linearRegistros);
        fillCoponents();
        btnEnviarRegistro.setOnClickListener(view -> {
            String inputEmpty = componentsViews.checkFillInputs();
            if (inputEmpty != null) {
                Common.createAlertDialog(this, "Aviso", String.format("Falta llenar el campo: %s", inputEmpty));
                return;
            }
            HashMap<String, String> hashMap = componentsViews.getValueInputs();
            if (hashMap == null || hashMap.isEmpty()) {
                Common.createAlertDialog(this, "Aviso", "No se pudo obtener los campos");
                return;
            }
            Usuario usuario = new Usuario();
            String valor = hashMap.get("telefono");
            String err = null;
            if (valor == null || valor.length() != 10) {
                err = "El número debe ser exactamente 10 digitos";
            }
            usuario.setTelefono(valor);
            valor = hashMap.get("correo");
            if (!isValidEmail(valor)) {
                err = "El correo no es válido";
            }
            usuario.setCorreo(valor);
            valor = hashMap.get("distrito");
            if (valor == null || !Common.checkIfNumber(valor)) {
                err = "El distrito ingresada es inválida";
            } else {
                usuario.setDistrito(Integer.parseInt(valor));
            }
            String cargoStr = hashMap.get("cargo_p");
            if (cargoStr == null || !cargoStr.contains("true")) {
                err = "Seleccione al menos un cargo";
            }
            if (err != null) {
                Common.createAlertDialog(this, "Error", err);
                return;
            }
            usuario.setNombre(hashMap.get("nombre"));
            usuario.setApellido(hashMap.get("apellido"));
            usuario.setCoordinadornombre(hashMap.get("coordinadornombre"));
            usuario.setCoordinadorapellido(hashMap.get("coordinadorapellido"));
            usuario.setEstadoId(idEstado);
            usuario.setMunicipioId(idMunicipio);
            // sincronizamos para revisar si hay un distrito disponible con ese numero y en ese estado
            showDialog();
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
        });
    }

    void fillCoponents() {
        List<CompontentResource<?>> compontentResourceList = new ArrayList<>();
        compontentResourceList.add(new CompontentResource<>("Nombre", 50, InputType.TYPE_TEXT_VARIATION_PERSON_NAME, "nombre"));
        compontentResourceList.add(new CompontentResource<>("Apellido", 50, InputType.TYPE_TEXT_VARIATION_PERSON_NAME, "apellido"));
        compontentResourceList.add(new CompontentResource<>("Teléfono", 10, InputType.TYPE_CLASS_NUMBER, "telefono"));
        compontentResourceList.add(new CompontentResource<>("Correo", 100, InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS, "correo"));
        compontentResourceList.add(new CompontentResource<>("Nombre Coordinador", 50, InputType.TYPE_TEXT_VARIATION_PERSON_NAME, "coordinadornombre"));
        compontentResourceList.add(new CompontentResource<>("Apellido Coordinador", 50, InputType.TYPE_TEXT_VARIATION_PERSON_NAME, "coordinadorapellido"));

        compontentResourceList.add(new CompontentResource<>("Estado"));
        List<Estado> estadoList = catalogosService.getEstadoService().getAll();
        compontentResourceList.add(new CompontentResource<>("Estado", Estado::getNombre, "estado", estadoList, (estado, i) -> {
            idEstado = estado.getId();
            getMunicipios();
        }));

        compontentResourceList.add(new CompontentResource<>("Municipio"));
        compontentResourceList.add(new CompontentResource<>("municipio", Municipio::getNombre, "municipio", new ArrayList<>(), (municipio, i) -> idMunicipio = municipio.getId()));
        List<Cargo> candidatosList = catalogosService.getCargoService().getAll();
        compontentResourceList.add(new CompontentResource<>("Distrito", 3, InputType.TYPE_CLASS_NUMBER, "distrito"));
        compontentResourceList.add(new CompontentResource<>("Seleccione los cargos"));
        compontentResourceList.add(new CompontentResource<>("Cargos", Cargo::getDescripcion, "cargo", candidatosList, 3, (cargo, tag, i, checked) -> {
            if (checked) {
                if (!integerList.contains(cargo.getId())) {
                    integerList.add(cargo.getId());
                }
            } else {
                integerList.remove((Object) cargo.getId());
            }
        }));
        componentsViews.fillLinearLayout(compontentResourceList);
    }

    public void hideDialog() {
        showPopupProgressSpinner(this, false);
        btnEnviarRegistro.setEnabled(true);
    }

    public void showDialog() {
        showPopupProgressSpinner(this, true);
        btnEnviarRegistro.setEnabled(false);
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
                componentsViews.setInfoSpinner("municipio", municipioList.stream().map(Municipio::getNombre).toArray(String[]::new), municipioList);
            });
        });
    }
}