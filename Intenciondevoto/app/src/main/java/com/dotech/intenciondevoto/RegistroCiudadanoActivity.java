package com.dotech.intenciondevoto;

import static com.dotech.intenciondevoto.utils.Common.isValidEmail;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.dotech.intenciondevoto.databinding.ActivityRegistroCiudadanoBinding;
import com.dotech.intenciondevoto.databinding.ItemIntencionVotoBinding;
import com.dotech.intenciondevoto.db.serviceimpl.CatalogosServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.CiudadanoServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.IntencionCiudadanoServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.UsuarioCandidatosServiceImpl;
import com.dotech.intenciondevoto.db.serviceimpl.ViviendaServiceImpl;
import com.dotech.intenciondevoto.db.tables.Candidato;
import com.dotech.intenciondevoto.db.tables.Ciudadano;
import com.dotech.intenciondevoto.db.tables.CiudadanoIntencion;
import com.dotech.intenciondevoto.db.tables.SegmentoCategorias;
import com.dotech.intenciondevoto.db.tables.UsuarioCandidatos;
import com.dotech.intenciondevoto.models.CandidatosDto;
import com.dotech.intenciondevoto.models.NetworkResult;
import com.dotech.intenciondevoto.network.QueryRequest;
import com.dotech.intenciondevoto.utils.Common;
import com.dotech.intenciondevoto.utils.SingleShotLocationProvider;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RegistroCiudadanoActivity extends AppCompatActivity {

    private static final String TAG = RegistroCiudadanoActivity.class.getName();
    private ActivityRegistroCiudadanoBinding binding;
    private int idVivienda, idCiudadano;
    private double lat = -1000, longitude = -1000;

    private CiudadanoServiceImpl ciudadanoService;
    private IntencionCiudadanoServiceImpl intencionService;
    private ViviendaServiceImpl viviendaService;
    private CatalogosServiceImpl catalogosService;

    private List<UsuarioCandidatos> listUsuarioCandidatos;
    private boolean isNewCiudadano = true;
    private boolean isListadoCiudadano = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegistroCiudadanoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        initServices();
        idVivienda = getIntent().getIntExtra("idVivienda", -1);
        idCiudadano = getIntent().getIntExtra("idCiudadano", -1);
        isListadoCiudadano = getIntent().getBooleanExtra("isListadoCiudadano", false);
        setupCatalogos();
        if (idCiudadano != -1) isNewCiudadano = false;
        if (isNewCiudadano) {
            fillDynamicIntenciones(null);
            obtenerLocalizacion();
        } else {
            cargarDatosCiudadano();
        }
        binding.btnRegistroCiudadano.setOnClickListener(v -> {
            if (isNewCiudadano) {
                handleNewCiudadano();
            } else {
                MaterialAlertDialogBuilder builder = Common.createAlertDialogBuilder(this, "Aviso", "¿Desea confirmar los cambios?");
                builder.setPositiveButton(R.string.si, (dialogInterface, i) -> handleEdit())
                        .setNegativeButton(R.string.no, (dialogInterface, i) -> {
                        }).show();
            }
        });
    }

    private void setupCatalogos() {
        // Configurar Sexo
        String[] opcionesSexo = {"Hombre", "Mujer", "Otro"};
        ArrayAdapter<String> adapterSexo = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, opcionesSexo);
        binding.actvGenero.setAdapter(adapterSexo);
        List<SegmentoCategorias> segmentosList = catalogosService.getSegmentoService().getAll();
        ArrayAdapter<SegmentoCategorias> adapterSeg = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, segmentosList);
        binding.actvSegmento.setAdapter(adapterSeg);
        binding.actvSegmento.setOnItemClickListener((parent, view, position, id) -> {
            SegmentoCategorias seleccionado = (SegmentoCategorias) parent.getItemAtPosition(position);
            binding.actvSegmento.setTag(seleccionado.getId());
        });
    }

    private void handleEdit() {
        if (camposIncorrectos(true)) return;
        Common.showPopupProgressSpinner(this, true);
        List<CandidatosDto> candidatosListObject = new ArrayList<>();
        for (int i = 0; i < binding.containerIntenciones.getChildCount(); i++) {
            View view = binding.containerIntenciones.getChildAt(i);
            UsuarioCandidatos uc = (UsuarioCandidatos) view.getTag();
            AutoCompleteTextView spIntencion = view.findViewById(R.id.spinnerIntencion);
            MaterialCheckBox chkPromovido = view.findViewById(R.id.checkPromovido);
            String intencionTexto = spIntencion.getText().toString();
            boolean isPromovido = chkPromovido.isChecked();
            if (intencionTexto.equals("Si")) {
                candidatosListObject.add(new CandidatosDto(
                        uc.getIdcargo(),
                        uc.getNombreCandidato(),
                        isPromovido ? "Si" : "No",
                        uc.getIdCandidato()
                ));
            }
        }
        // 4. Ejecutar la actualización en segundo plano
        ejecutarEdicion(candidatosListObject);
    }

    private void ejecutarEdicion(@NonNull List<CandidatosDto> candidatosList) {
        if (candidatosList.isEmpty()) {
            finish();
            return;
        }
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());
        executor.execute(() -> {
            QueryRequest request = new QueryRequest();
            NetworkResult<String> resp = request.actualizarIntencionesVotoBatch(idCiudadano, candidatosList);
            handler.post(() -> {
                Common.showPopupProgressSpinner(this, false);
                if (resp.isSuccess()) {
                    boolean dbOk = intencionService.actualizarIntencion(idCiudadano, candidatosList);
                    if (dbOk) {
                        Common.createAlertDialog(this, "Aviso", "¡Registro editado correctamente!", (dialog, which) -> {
                            if (isListadoCiudadano) {
                                Intent intent = new Intent();
                                intent.putExtra("syncData", true);
                                setResult(Activity.RESULT_OK, intent);
                            }
                            finish();
                        });
                    } else {
                        Common.logError(TAG, "Error DB Local: " + intencionService.getLastErrorDB());
                    }
                } else {
                    Common.createAlertDialog(this, "Error de actualización", resp.getError());
                }
            });
        });
    }

    private void initServices() {
        UsuarioCandidatosServiceImpl usuarioCandidatosService = new UsuarioCandidatosServiceImpl(this);
        ciudadanoService = new CiudadanoServiceImpl(this);
        intencionService = new IntencionCiudadanoServiceImpl(this);
        viviendaService = new ViviendaServiceImpl(this);
        catalogosService = new CatalogosServiceImpl(this);
        listUsuarioCandidatos = usuarioCandidatosService.getAll();
    }


    private void obtenerLocalizacion() {
        Common.showPopupProgressSpinner(this, true);
        SingleShotLocationProvider.requestSingleUpdate(this, location -> {
            lat = location.latitude;
            longitude = location.longitude;
            Common.showPopupProgressSpinner(this, false);
        });
    }

    private void handleNewCiudadano() {
        if (camposIncorrectos(false)) return;
        Ciudadano c = buildCiudadanoFromUI();
        List<CiudadanoIntencion> intenciones = buildIntencionesFromUI();
        new MaterialAlertDialogBuilder(this)
                .setTitle("Confirmar")
                .setMessage("¿Desea registrar este ciudadano?")
                .setPositiveButton("Sí", (d, i) -> ejecutarRegistro(c, intenciones))
                .setNegativeButton("No", null)
                .show();
    }

    private boolean camposIncorrectos(boolean isEditando) {
        boolean valid = true;
        if (!isEditando && lat == -1000) {
            Common.createAlertDialog(this, "Error", "Esperando localización...");
            return true;
        }
        // nombre
        binding.tilNombre.setError(null);
        String nombre = Objects.requireNonNull(binding.etNombre.getText()).toString();
        if (nombre.isEmpty() || nombre.length() < 3) {
            binding.tilNombre.setError("Ingrese nombre");
            valid = false;
        }
        // appelido
        String apellidos = Objects.requireNonNull(binding.etApellidos.getText()).toString();
        if (apellidos.isEmpty() || apellidos.length() < 3) {
            binding.tilApellidos.setError("Ingrese apellidos");
            valid = false;
        } else {
            binding.tilApellidos.setError(null);
        }
        // edad
        binding.tilEdad.setError(null);
        String edad = Objects.requireNonNull(binding.etEdad.getText()).toString();
        if (edad.isEmpty()) {
            binding.tilEdad.setError("Ingrese edad");
            valid = false;
        }
        try {
            int edadInt = Integer.parseInt(edad);
            if (edadInt < 18) {
                binding.tilEdad.setError("Edad mínima 18 años");
                valid = false;
            }
            if (edadInt > 120) {
                binding.tilEdad.setError("Edad máxima 120 años");
                valid = false;
            }
        } catch (NumberFormatException e) {
            binding.tilEdad.setError("Ingrese un número válido");
            valid = false;
        }
        // genero
        if (binding.actvGenero.getText().toString().isEmpty()) {
            binding.tilGenero.setError("Seleccione género");
            valid = false;
        } else {
            binding.tilGenero.setError(null);
        }
        // correo
        if (!isValidEmail(Objects.requireNonNull(binding.etCorreo.getText()).toString())) {
            binding.tilCorreo.setError("Email no válido");
            valid = false;
        } else {
            binding.tilCorreo.setError(null);
        }
        // telefono
        String telefono = Objects.requireNonNull(binding.etTelefono.getText()).toString();
        binding.tilTelefono.setError(null);
        if (telefono.isEmpty()) {
            binding.tilTelefono.setError("Ingrese teléfono");
            valid = false;
        }
        if (telefono.length() < 9) {
            binding.tilTelefono.setError("Teléfono no válido");
            valid = false;
        }
        // intencion
        for (int i = 0; i < binding.containerIntenciones.getChildCount(); i++) {
            View itemView = binding.containerIntenciones.getChildAt(i);
            AutoCompleteTextView spIntencion = itemView.findViewById(R.id.spinnerIntencion);
            TextInputLayout tilIntencion = (TextInputLayout) spIntencion.getParent().getParent();
            String seleccion = spIntencion.getText().toString();
            if (seleccion.isEmpty() || seleccion.equalsIgnoreCase("Seleccione una opción")) {
                tilIntencion.setError("Debe seleccionar una intención");
                valid = false;
            } else {
                tilIntencion.setError(null);
            }
            if (seleccion.equals("No")) {
                AutoCompleteTextView spOtros = itemView.findViewById(R.id.spinnerOtros);
                TextInputLayout tilOtros = (TextInputLayout) spOtros.getParent().getParent();
                if (spOtros.getText().toString().isEmpty()) {
                    tilOtros.setError("Especifique el otro candidato");
                    valid = false;
                } else {
                    tilOtros.setError(null);
                }
            }
        }

        return !valid;
    }

    @NonNull
    private Ciudadano buildCiudadanoFromUI() {
        Ciudadano c = new Ciudadano();
        c.setNombre(Objects.requireNonNull(binding.etNombre.getText()).toString());
        c.setApellido(Objects.requireNonNull(binding.etApellidos.getText()).toString());
        c.setTelefono(Objects.requireNonNull(binding.etTelefono.getText()).toString());
        c.setCorreoelectronico(Objects.requireNonNull(binding.etCorreo.getText()).toString());
        c.setIne(Objects.requireNonNull(binding.etIne.getText()).toString());
        c.setSexo(binding.actvGenero.getText().toString());
        if (!binding.actvSegmento.getText().toString().isEmpty()) {
            c.setIdsegmento((int) binding.actvSegmento.getTag());
        }
        c.setNotas(Objects.requireNonNull(binding.etNotas.getText()).toString().trim());
        c.setEdad(Integer.parseInt(Objects.requireNonNull(binding.etEdad.getText()).toString()));
        c.setViviendaId(idVivienda);
        c.setLatitude(lat);
        c.setLongitude(longitude);
        c.setFecha(new Date());
        return c;
    }

    @NonNull
    private List<CiudadanoIntencion> buildIntencionesFromUI() {
        List<CiudadanoIntencion> lista = new ArrayList<>();
        for (int i = 0; i < binding.containerIntenciones.getChildCount(); i++) {
            View v = binding.containerIntenciones.getChildAt(i);
            UsuarioCandidatos uc = (UsuarioCandidatos) v.getTag();
            AutoCompleteTextView spInt = v.findViewById(R.id.spinnerIntencion);
            MaterialCheckBox chk = v.findViewById(R.id.checkPromovido);
            CiudadanoIntencion ci = new CiudadanoIntencion();
            ci.setIdCargo(uc.getIdcargo());
            String intencion = spInt.getText().toString();
            ci.setIntencionVoto(intencion);
            ci.setPromovido(chk.isChecked() ? "Si" : "No");
            if (intencion.equals("Si")) {
                ci.setIdCandidato(uc.getIdCandidato());
            } else if (intencion.equals("No")) {
                AutoCompleteTextView spinnerOtros = v.findViewById(R.id.spinnerOtros);
                int candidatoOtroId = (int) spinnerOtros.getTag();
                ci.setIdCandidato(candidatoOtroId);
            }
            ci.setNombreCandidato(uc.getNombreCandidato());
            lista.add(ci);
        }
        return lista;
    }

    private void ejecutarRegistro(Ciudadano c, List<CiudadanoIntencion> lista) {
        Common.showPopupProgressSpinner(this, true);
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            QueryRequest request = new QueryRequest();
            String error = request.createRegistroCiudadano(c, lista, ciudadanoService, intencionService);
            new Handler(Looper.getMainLooper()).post(() -> {
                Common.showPopupProgressSpinner(this, false);
                if (error == null) {
                    viviendaService.addNumPersonas(idVivienda);
                    limpiarYNotificar();
                } else {
                    Common.createAlertDialog(this, "Error", error);
                }
            });
        });
    }

    private void limpiarYNotificar() {
        new MaterialAlertDialogBuilder(this)
                .setMessage("Registro exitoso. ¿Seguir registrando?")
                .setPositiveButton("Sí", (d, i) -> {
                    binding.etNombre.setText("");
                    binding.etApellidos.setText("");
                    binding.etEdad.setText("");
                    binding.etTelefono.setText("");
                    binding.etCorreo.setText("");
                    binding.etIne.setText("");
                    fillDynamicIntenciones(null);
                })
                .setNegativeButton("No", (d, i) -> finish())
                .show();
    }

    private void cargarDatosCiudadano() {
        Ciudadano c = ciudadanoService.getById(idCiudadano);
        if (c != null) {
            binding.etNombre.setText(c.getNombre());
            binding.etNombre.setEnabled(false);
            binding.etApellidos.setText(c.getApellido());
            binding.etApellidos.setEnabled(false);
            binding.etEdad.setText(String.valueOf(c.getEdad()));
            binding.etEdad.setEnabled(false);
            binding.etTelefono.setText(c.getTelefono());
            binding.etTelefono.setEnabled(false);
            binding.etCorreo.setText(c.getCorreoelectronico());
            binding.etCorreo.setEnabled(false);
            binding.etIne.setText(c.getIne());
            binding.etIne.setEnabled(false);
            binding.actvGenero.setText(c.getSexo(), false);
            binding.tilGenero.setEnabled(false);
            SegmentoCategorias segmento = catalogosService.getSegmentoService().getById(c.getIdsegmento());
            if (segmento != null) {
                binding.actvSegmento.setText(segmento.getDescripcion(), false);
            }
            binding.etNotas.setText(c.getNotas());
            binding.actvGenero.setEnabled(false);
            binding.actvSegmento.setEnabled(false);
            binding.tilSegmento.setEnabled(false);
            binding.etNotas.setEnabled(false);

            binding.btnRegistroCiudadano.setText(R.string.confirmar_cambios);
        }
        List<CiudadanoIntencion> intencionesGuardadas = intencionService.getIntencionCiudanoByIdCiudadano(idCiudadano);
        fillDynamicIntenciones(intencionesGuardadas);
    }

    CiudadanoIntencion previa = null;

    private void fillDynamicIntenciones(List<CiudadanoIntencion> datosPrevios) {
        binding.containerIntenciones.removeAllViews();
        String[] opciones = {"Si", "No", "Abstencion"};
        for (UsuarioCandidatos userCand : listUsuarioCandidatos) {
            // Crear item de intencion
            ItemIntencionVotoBinding itemBinding = ItemIntencionVotoBinding.inflate(getLayoutInflater());
            itemBinding.txtCargoCandidato.setText(String.format("%s: %s",
                    userCand.getNombreCargo(), userCand.getNombreCandidato()));
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, opciones);
            itemBinding.spinnerIntencion.setAdapter(adapter);
            List<Candidato> candidatosList = catalogosService.getCandidatoService().getCandidatosOtros(userCand.getIdcargo(), userCand.getIdCandidato());
            ArrayAdapter<Candidato> adapterOtros = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, candidatosList);
            itemBinding.spinnerOtros.setAdapter(adapterOtros);
            itemBinding.spinnerOtros.setOnItemClickListener((parent, view, position, id) -> {
                Candidato seleccionado = (Candidato) parent.getItemAtPosition(position);
                itemBinding.spinnerOtros.setTag(seleccionado.getIdCandidato());
            });
            // si es un usuario existente, cargar datos previos
            if (datosPrevios != null) {
                previa = null;
                for (CiudadanoIntencion ci : datosPrevios) {
                    if (ci.getIdCargo() == userCand.getIdcargo()) {
                        previa = ci;
                        break;
                    }
                }
                if (previa != null) {
                    itemBinding.spinnerIntencion.setText(previa.getIntencionVoto(), false);
                    if (previa.getIntencionVoto().equals("Si")) {
                        itemBinding.spinnerLayout.setEnabled(false);
                        itemBinding.spinnerIntencion.setEnabled(false);
                    }
                    boolean promovido = "Si".equalsIgnoreCase(previa.getPromovido());
                    itemBinding.checkPromovido.setChecked(promovido);
                    if (promovido) {
                        itemBinding.checkPromovido.setEnabled(false);
                    } else {
                        itemBinding.checkPromovido.setVisibility(View.GONE);
                    }
                    // Manejar visibilidad inicial según el valor cargado
                    if ("No".equals(previa.getIntencionVoto())) {
                        itemBinding.tilOtroCandidato.setVisibility(View.VISIBLE);
                        Candidato candidatoSeleccionado = candidatosList.stream()
                                .filter(c -> c.getIdCandidato() == previa.getIdCandidato())
                                .findFirst()
                                .orElse(null); // Si no lo encuentra, devuelve null
                        if (candidatoSeleccionado != null) {
                            // USAMOS FALSE para que no se filtre el adaptador al cargar el dato
                            itemBinding.spinnerOtros.setText(candidatoSeleccionado.toString(), false);
                            itemBinding.spinnerOtros.setTag(candidatoSeleccionado.getIdCandidato());
                        }
                    } else if ("Si".equals(previa.getIntencionVoto())) {
                        itemBinding.checkPromovido.setVisibility(View.VISIBLE);
                    }
                }
            }
            // Listeners para interacción del usuario
            itemBinding.spinnerIntencion.setOnItemClickListener((parent, view, position, id) -> {
                String val = opciones[position];
                itemBinding.tilOtroCandidato.setVisibility(val.equals("No") ? View.VISIBLE : View.GONE);
                itemBinding.checkPromovido.setVisibility(val.equals("Si") ? View.VISIBLE : View.GONE);
            });
            // Guardar metadata en el tag para recuperarlo al guardar
            itemBinding.getRoot().setTag(userCand);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            layoutParams.setMargins(0, 10, 0, 10);
            itemBinding.getRoot().setLayoutParams(layoutParams);
            binding.containerIntenciones.addView(itemBinding.getRoot());
        }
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