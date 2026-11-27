package com.dotech.intenciondevoto;

import static com.dotech.intenciondevoto.utils.Common.changeActionBarColor;
import static com.dotech.intenciondevoto.utils.Common.showPopupProgressSpinner;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.dotech.intenciondevoto.components.ComponentsViews;
import com.dotech.intenciondevoto.components.CompontentResource;
import com.dotech.intenciondevoto.db.serviceimpl.CandidatoServiceImpl;
import com.dotech.intenciondevoto.db.tables.Candidato;
import com.dotech.intenciondevoto.db.tables.Usuario;
import com.dotech.intenciondevoto.models.NetworkResult;
import com.dotech.intenciondevoto.network.QueryRequest;
import com.dotech.intenciondevoto.utils.Common;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

public class AddUserCandidatosActivity extends AppCompatActivity {
    private ComponentsViews componentsViews;
    private Usuario usuario;
    private String cargoStr;
    private CandidatoServiceImpl candidatoService;
    private Button btnEnviarAddUser;

    private final HashMap<Integer, Integer> candHashMap = new HashMap<>();

    String msgError = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_user_candidatos);
        changeActionBarColor(this, getSupportActionBar(), R.color.secondary);
        usuario = (Usuario) getIntent().getSerializableExtra("usuarioData");
        cargoStr = getIntent().getStringExtra("cargos");
        candidatoService = new CandidatoServiceImpl(this);
        LinearLayout linearAddUser = findViewById(R.id.linearAddUser);
        componentsViews = new ComponentsViews(this, linearAddUser);
        fillComponents();
        btnEnviarAddUser = findViewById(R.id.btnEnviarAddUser);
        btnEnviarAddUser.setOnClickListener(view -> {
            String data = componentsViews.checkFillInputs();
            if (data != null) {
                Common.createAlertDialog(this, "Aviso", String.format("Falta llenar el campo: %s", data));
                return;
            }
            MaterialAlertDialogBuilder builder = Common.createAlertDialogBuilder(this, "Aviso", "¿Desea confirmar este usuario?");
            builder.setPositiveButton(R.string.si, (dialogInterface, i) -> handleInput())
                    .setNegativeButton(R.string.no, (dialogInterface, i) -> {
                    }).show();

        });
    }

    void fillComponents() {
        List<CompontentResource<?>> compontentResourceList = new ArrayList<>();
        String[] cargosArray = cargoStr.split(",");
        List<Candidato> senadoresList = candidatoService.getAll();
        if (Objects.equals(cargosArray[0], "0:true")) {
            compontentResourceList.add(new CompontentResource<>("Diputado"));
            compontentResourceList.add(new CompontentResource<>("Diputado", Candidato::getNombre, "diputado",
                    senadoresList.stream().filter(c -> c.getIdCargo() == 1).collect(Collectors.toList()), (c, i) -> setCandidatosHashmap(1, c.getIdCandidato())));
        }
        if (Objects.equals(cargosArray[1], "1:true")) {
            compontentResourceList.add(new CompontentResource<>("Senador"));
            compontentResourceList.add(new CompontentResource<>("Senador", Candidato::getNombre, "senador",
                    senadoresList.stream().filter(c -> c.getIdCargo() == 2).collect(Collectors.toList()), (c, i) -> setCandidatosHashmap(2, c.getIdCandidato())));
        }
        if (Objects.equals(cargosArray[2], "2:true")) {
            compontentResourceList.add(new CompontentResource<>("Alcalde"));
            compontentResourceList.add(new CompontentResource<>("Alcalde", Candidato::getNombre, "alcalde",
                    senadoresList.stream().filter(c -> c.getIdCargo() == 3).collect(Collectors.toList()), (c, i) -> setCandidatosHashmap(3, c.getIdCandidato())));
        }
        if (Objects.equals(cargosArray[3], "3:true")) {
            compontentResourceList.add(new CompontentResource<>("Gobernador"));
            compontentResourceList.add(new CompontentResource<>("Gobernador", Candidato::getNombre, "gobernador",
                    senadoresList.stream().filter(c -> c.getIdCargo() == 4).collect(Collectors.toList()), (c, i) -> setCandidatosHashmap(4, c.getIdCandidato())));
        }
        if (Objects.equals(cargosArray[4], "4:true")) {
            compontentResourceList.add(new CompontentResource<>("Presidente"));
            compontentResourceList.add(new CompontentResource<>("Presidente", Candidato::getNombre, "presidente",
                    senadoresList.stream().filter(c -> c.getIdCargo() == 5).collect(Collectors.toList()), (c, i) -> setCandidatosHashmap(5, c.getIdCandidato())));
        }
        componentsViews.fillLinearLayout(compontentResourceList);
    }

    private void handleInput() {
        showDialog();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());
        executor.execute(() -> {
            QueryRequest request = new QueryRequest();
            NetworkResult<String> resp = request.createNewUser(usuario, candHashMap);
            if (resp.isSuccess()) {
                handler.post(() -> {
                    hideDialog();
                    btnEnviarAddUser.setEnabled(false);
                    Common.createAlertDialog(this, "Aviso", "Usuario creado!",
                            (dialogInterface, i) -> {
                                Intent intent = new Intent(this, LoginActivity.class);
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                startActivity(intent);
                            });
                });
            } else {
                if (resp.getStatusCode() == 409) {
                    msgError = "El teléfono ya está registrado en el sistema";
                } else {
                    msgError = "Error al crear usuario: " + resp.getError();
                }
                handler.post(() -> {
                    hideDialog();
                    Common.createAlertDialog(this, "Aviso", msgError);
                });
            }
        });
    }

    public void hideDialog() {
        showPopupProgressSpinner(this, false);
        btnEnviarAddUser.setEnabled(true);
    }

    public void showDialog() {
        showPopupProgressSpinner(this, true);
        btnEnviarAddUser.setEnabled(false);
    }

    private void setCandidatosHashmap(int key, int value) {
        if (candHashMap.get(key) == null) {
            candHashMap.put(key, value);
        } else {
            candHashMap.replace(key, value);
        }
    }
}