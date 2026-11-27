
package com.dotech.intenciondevoto;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import static com.dotech.intenciondevoto.utils.Common.showPopupProgressSpinner;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.ArrayRes;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.dotech.intenciondevoto.db.tables.Municipio;
import com.dotech.intenciondevoto.models.NetworkResult;
import com.dotech.intenciondevoto.network.QueryRequest;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddCandidatosActivity extends AppCompatActivity {

    private Spinner spMunicipios;
    private TextView txtMunicipio;
    private Button btnAddMunicipio;
    private Spinner spEstados;
    private Spinner spCargos;
    private Spinner spPartidos;

    private TextView txtEstado;
    private EditText txtNombreCandidato;
    private Button btnEnviar;

    private EditText txtDistrito;
    private View layDistrito;

    private String clave = "";

    private List<Municipio> municipiosList = new ArrayList<>();

    private Municipio municipioSelected = null;

    private int cargoSeleccionado = 0;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final Handler handler = new Handler(Looper.getMainLooper());
    QueryRequest request;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_candidatos);
        spEstados = findViewById(R.id.sp_estados);
        spCargos = findViewById(R.id.sp_cargos);
        spPartidos = findViewById(R.id.sp_partidos);
        spMunicipios = findViewById(R.id.sp_municipios);
        txtDistrito = findViewById(R.id.txt_distrito);
        layDistrito = findViewById(R.id.lay_distrito);
        txtEstado = findViewById(R.id.textView2);
        txtMunicipio = findViewById(R.id.txt_municipio);
        txtNombreCandidato = findViewById(R.id.txt_nombre_candidato);
        btnAddMunicipio = findViewById(R.id.btn_add_municipio);
        btnEnviar = findViewById(R.id.btn_enviar);
        // spinners
        confSpinners(spEstados, R.array.estados);
        confSpinners(spCargos, R.array.cargos);
        confSpinners(spMunicipios, R.array.empty_array);
        confSpinners(spPartidos, R.array.partidos_array);
        hideShowMunicipiosText(false);
        request = new QueryRequest();
        spCargos.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                cargoSeleccionado = i;
                boolean requiereDistrito = (i == 1);
                layDistrito.setVisibility(requiereDistrito ? VISIBLE : GONE);
                if (!requiereDistrito) {
                    txtDistrito.setText("");
                }
                boolean requiereEstado = i >= 1 && i <= 4;
                txtEstado.setVisibility(requiereEstado ? VISIBLE : GONE);
                spEstados.setVisibility(requiereEstado ? VISIBLE : GONE);
                clave = "";
                municipioSelected = null;
                municipiosList.clear();
                hideShowMunicipiosText(false);
                spEstados.setSelection(0, false);
                cargarListaVaciaMunicipios();
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
            }
        });

        // LISTENER DE ESTADOS
        spEstados.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                if (i == 0) {
                    clave = "";
                    municipioSelected = null;
                    return;
                }
                clave = getResources()
                        .getStringArray(R.array.estados_claves)[i];
                if (cargoSeleccionado == 3) {
                    cargarMunicipios();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
            }
        });

        // LISTENER DE MUNICIPIOS
        spMunicipios.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                if (i == 0) {
                    municipioSelected = null;
                    return;
                }
                if (i - 1 < municipiosList.size()) {
                    municipioSelected = municipiosList.get(i - 1);
                } else {
                    municipioSelected = null;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
            }
        });

        // BOTÓN AGREGAR MUNICIPIO
        btnAddMunicipio.setOnClickListener(view -> mostrarDialogMunicipio());
        // BOTÓN ENVIAR
        btnEnviar.setOnClickListener(view -> {
            if (validarFormulario()) {
                String nombre = txtNombreCandidato.getText()
                        .toString()
                        .trim()
                        .replaceAll("\\s+", " ");
                clave = null;
                if (cargoSeleccionado >= 1 && cargoSeleccionado <= 4) {
                    clave = getResources()
                            .getStringArray(R.array.estados_claves)
                            [spEstados.getSelectedItemPosition()];
                }
                int partidoPos = spPartidos.getSelectedItemPosition();
                String strDistrito = layDistrito.getVisibility() == VISIBLE ? txtDistrito.getText().toString().trim() : "0";
                executor.execute(() -> {
                    String resp = request.addCandidato(
                            nombre,
                            cargoSeleccionado,
                            partidoPos,
                            clave,
                            cargoSeleccionado == 3 ? municipioSelected.getId() : 0,
                            Integer.parseInt((strDistrito))
                    );
                    handler.post(() -> {
                        if (resp == null) {
                            mostrarSnackbar("Candidato creado!!!");
                            initialState();
                        } else {
                            mostrarSnackbar(resp);
                        }
                    });
                });
            }
        });
    }

    // MOSTRAR SNACKBAR
    private void mostrarSnackbar(String mensaje) {

        Snackbar.make(btnEnviar, mensaje, Snackbar.LENGTH_LONG)
                .setAnchorView(btnEnviar)
                .show();
    }

    // VALIDAR FORMULARIO
    private boolean validarFormulario() {
        String nombre = txtNombreCandidato.getText()
                .toString()
                .trim()
                .replaceAll("\\s+", " ");
        // VALIDAR NOMBRE
        if (nombre.isEmpty()) {
            txtNombreCandidato.setError("Ingresa el nombre del candidato");
            txtNombreCandidato.requestFocus();
            return false;
        }
        if (nombre.length() < 3) {
            txtNombreCandidato.setError("El nombre debe tener al menos 3 caracteres");
            txtNombreCandidato.requestFocus();
            return false;
        }
        if (nombre.length() > 50) {
            txtNombreCandidato.setError("Máximo 50 caracteres");
            txtNombreCandidato.requestFocus();
            return false;
        }
        // VALIDAR CARACTERES DEL NOMBRE
        if (!nombre.matches("[\\p{L}]+(?:[ '\\u2019-][\\p{L}]+)*")) {
            txtNombreCandidato.setError("El nombre contiene caracteres no válidos");
            txtNombreCandidato.requestFocus();
            return false;
        }
        // VALIDAR PARTIDO
        if (spPartidos.getSelectedItemPosition() == 0) {
            mostrarSnackbar("Selecciona un partido político");
            spPartidos.requestFocus();
            return false;
        }
        // VALIDAR CARGO
        if (cargoSeleccionado < 1 || cargoSeleccionado > 5) {
            mostrarSnackbar("Selecciona un cargo");
            return false;
        }
        // CARGOS 1, 2, 3 Y 4 REQUIEREN ESTADO
        if (cargoSeleccionado <= 4) {
            if (spEstados.getSelectedItemPosition() == 0) {
                mostrarSnackbar("Selecciona un estado");
                spEstados.requestFocus();
                return false;
            }
        }
        // CARGO 3 REQUIERE MUNICIPIO
        if (cargoSeleccionado == 3) {
            if (spMunicipios.getSelectedItemPosition() == 0 ||
                    municipioSelected == null) {
                mostrarSnackbar("Selecciona un municipio");
                spMunicipios.requestFocus();
                return false;
            }
        }
        // VALIDAR DISTRITO SI ESTÁ VISIBLE
        if (layDistrito.getVisibility() == VISIBLE) {
            String distrito = txtDistrito.getText()
                    .toString()
                    .trim();
            if (distrito.isEmpty()) {
                txtDistrito.setError("Ingresa el distrito");
                txtDistrito.requestFocus();
                return false;
            }
        }
        return true;
    }

    private void hideShowMunicipiosText(boolean show) {
        spMunicipios.setVisibility(show ? VISIBLE : GONE);
        txtMunicipio.setVisibility(show ? VISIBLE : GONE);
        btnAddMunicipio.setVisibility(show ? VISIBLE : GONE);
        if (!show) {
            municipioSelected = null;
        }
    }

    public void confSpinners(@NonNull final Spinner spinner, @ArrayRes int res) {
        spinner.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_spinner));
        spinner.setAdapter(
                new ArrayAdapter<CharSequence>(
                        this,
                        R.layout.template_spinner,
                        getResources().getStringArray(res)
                )
        );
        spinner.setSelection(0, false);
    }

    private void cargarListaVaciaMunicipios() {
        municipiosList.clear();
        String[] lista = {" "};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                R.layout.template_spinner,
                lista
        );
        spMunicipios.setAdapter(adapter);
        spMunicipios.setSelection(0);
    }

    // MOSTRAR PROGRESS
    public void hideDialog() {
        showPopupProgressSpinner(this, false);
    }

    public void showDialog() {
        showPopupProgressSpinner(this, true);
    }

    // CONSULTAR MUNICIPIOS
    private void cargarMunicipios() {
        if (clave.isEmpty()) return;
        final String claveConsulta = clave;
        showDialog();
        executor.execute(() -> {
            NetworkResult<List<Municipio>> resultado = request.getMunicipiosByClave(claveConsulta);
            handler.post(() -> {
                hideDialog();
                // revisa que no intente enviar el mismo resultado
                if (!claveConsulta.equals(clave) || cargoSeleccionado != 3) {
                    return;
                }
                hideShowMunicipiosText(true);
                municipiosList = resultado.isSuccess()
                        ? resultado.getData()
                        : new ArrayList<>();
                String[] lista = new String[municipiosList.size() + 1];
                lista[0] = "Seleccione un municipio";
                for (int i = 0; i < municipiosList.size(); i++) {
                    lista[i + 1] = municipiosList.get(i).getNombre();
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        this,
                        R.layout.template_spinner,
                        lista
                );
                spMunicipios.setAdapter(adapter);
                spMunicipios.setSelection(0);
            });
        });
    }

    private void mostrarDialogMunicipio() {
        View view = getLayoutInflater()
                .inflate(R.layout.dialog_municipio, null);
        EditText txtNombre = view.findViewById(R.id.txtNombreMunicipio);
        Button btnAceptar = view.findViewById(R.id.btnAceptar);
        Button btnCancelar = view.findViewById(R.id.btnCancelar);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(view)
                .create();
        btnAceptar.setOnClickListener(v -> {
            String nombre = txtNombre.getText()
                    .toString()
                    .trim()
                    .replaceAll("\\s+", " ");
            if (nombre.isEmpty()) {
                txtNombre.setError("Ingresa el nombre del municipio");
                txtNombre.requestFocus();
                return;
            }
            if (nombre.length() < 3 ||
                    !nombre.matches("[\\p{L}]+(?:[ '\\u2019-][\\p{L}]+)*")) {

                txtNombre.setError("Ingresa un nombre válido");
                txtNombre.requestFocus();
                return;
            }
            if (clave.isEmpty()) {
                mostrarSnackbar("Selecciona un estado");
                return;
            }
            String claveMunicipio = clave;
            showDialog();
            executor.execute(() -> {
                boolean creado = request.createMunicipio(
                        claveMunicipio,
                        nombre
                );
                handler.post(() -> {
                    hideDialog();
                    if (!creado) {
                        mostrarSnackbar(
                                "No se pudo agregar el municipio"
                        );
                    } else {
                        mostrarSnackbar(
                                "Municipio agregado correctamente"
                        );
                        cargarMunicipios();
                    }
                });
            });
            dialog.dismiss();
        });
        btnCancelar.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(
                    android.R.color.transparent
            );
        }
    }

    private void initialState() {
        spCargos.setSelection(0);
        txtEstado.setVisibility(GONE);
        spEstados.setSelection(0);
        spEstados.setVisibility(GONE);
        layDistrito.setVisibility(GONE);
        txtDistrito.setText("");
        txtNombreCandidato.setText("");
        spPartidos.setSelection(0);
        hideShowMunicipiosText(false);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (executor != null) {
            executor.shutdownNow();
        }
    }
}
